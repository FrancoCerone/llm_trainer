package com.cosmicdeflation.cryptogenerator.strategy.ema.position;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIterationLog;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.OrderException;
import com.cosmicdeflation.cryptogenerator.service.OrderService;
import com.cosmicdeflation.cryptogenerator.service.QuantityCalculationService;
import com.cosmicdeflation.cryptogenerator.service.TradeService;
import com.cosmicdeflation.cryptogenerator.strategy.ema.EmaLoggingService;
import com.cosmicdeflation.cryptogenerator.strategy.ema.IterationAdditionalData;
import com.cosmicdeflation.cryptogenerator.strategy.ema.StrategyAdditionalData;
import com.cosmicdeflation.cryptogenerator.strategy.ema.condition.*;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractor;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractorException;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static com.cosmicdeflation.cryptogenerator.strategy.param.ema.EmaStrategyParams.LEVERAGE;

@Service
@Log4j2
public class EmaPositionService {

    @Autowired
    private OrderService orderService;
    @Autowired
    private TradeService tradeService;
    @Autowired
    private EmaLoggingService loggingService;
    @Autowired
    private QuantityCalculationService quantityCalculationService;

    @Autowired
    private GradientConditionService gradientConditionService;
    @Autowired
    private CrossConditionService crossConditionService;
    @Autowired
    private RsiConditionService rsiConditionService;
    @Autowired
    private LastClosedOrderConditionService lastClosedOrderCondition;

    @Autowired
    protected ParameterExtractor parameterExtractor;

    /**
     * Restituisce "true" se ALMENO una delle tre condizioni (gradient/cross/rsi) è soddisfatta.
     */
    public boolean canOpenPosition(
            StrategyAdditionalData strategyData,
            IterationAdditionalData iterationData,
            Date iterationTime,
            TradingStrategy tradingStrategy,
            OpeningEmaPositionParamsDto params
    ) throws ParameterExtractorException {
        // NOTA: i metodi conditionOnXXXNotMet(...) restituiscono true se la condizione NON è soddisfatta,
        // quindi per avere "condizione soddisfatta" facciamo NOT.

        ConditionStatus gradientCondition = gradientConditionService.getGradientCondition(iterationData, params);

        ConditionStatus crossCondition = crossConditionService.getCrossCondition(strategyData, iterationData, iterationTime, tradingStrategy, params);

        ConditionStatus rsiCondition = rsiConditionService.getRsiCondition(strategyData, iterationTime, tradingStrategy,
                params.getRsiEventToOpenOpt(),
                params.getMaxIterationsWithinRsiOccurredToOpenShort());

        ConditionStatus lastClosed = lastClosedOrderCondition.getLastClosedOrderCondition(tradingStrategy, strategyData, iterationTime, params.getPositionSide());

        List<ConditionStatus> conditionList = Arrays.asList(gradientCondition, crossCondition, rsiCondition, lastClosed);

        return checkConditionList(conditionList);
    }

    public boolean checkConditionList(List<ConditionStatus> conditionList) {
        if (conditionList == null || conditionList.isEmpty()) {
            return false;
        }

        // Filtra le condizioni attive (non DISABLED)
        List<ConditionStatus> activeConditions = conditionList.stream()
                .filter(condition -> condition != ConditionStatus.DISABLED)
                .toList();

        // Se non ci sono condizioni attive, significa che tutte sono DISABLED -> ritorna false
        if (activeConditions.isEmpty()) {
            return false;
        }

        // Se ci sono condizioni attive, tutte devono essere MET
        return activeConditions.stream().allMatch(condition -> condition == ConditionStatus.MET);
    }


    /**
     * Apre una posizione LONG o SHORT.
     */
    public void openPosition(
            TradingStrategy tradingStrategy,
            StrategyAdditionalData strategyAdditionalData,
            StrategyIteration iteration,
            IterationAdditionalData iterationAdditionalData,
            Decimal closePrice,
            PositionSide shortOrLongPosition
    ) throws OrderException, ParameterExtractorException {
        // Creo la orderRequest
        CreateNewOrder orderRequest = createOrderRequest(tradingStrategy, closePrice, shortOrLongPosition);

        // Creo l'ordine sull'Exchange e sul DB
        OrderDto order = orderService.createOrder(tradingStrategy, orderRequest);

        // Apro il Trade
        tradeService.openTrade(order);

        // lo aggiungo alla Strategy Additional Data
        addOpenedOrderToStrategyAdditionalData(strategyAdditionalData, order);

        // Imposto i log su iteration
        iteration.getStrategyIterationLogList().get(0)
                .setOperationDone(StrategyIterationLog.OperationDone.OPENED_ORDERS);
        loggingService.appendLogMessage(iteration, "OPENED_ORDERS " + shortOrLongPosition);

        // Aggiorno i flag di IterationAdditionalData
        iterationAdditionalData.setShortOperationOpened(shortOrLongPosition.equals(PositionSide.SHORT));
        iterationAdditionalData.setLongOperationOpened(shortOrLongPosition.equals(PositionSide.LONG));
    }

    /**
     * Chiude una posizione esistente.
     */
    public void closePosition(
            TradingStrategy tradingStrategy,
            String message,
            StrategyAdditionalData strategyAdditionalData,
            StrategyIteration iteration,
            CandleStickDto candleStick
    ) throws OrderException {
        Optional<OrderDto> optionalOpenOrder = getOpenOrder(strategyAdditionalData);
        if (optionalOpenOrder.isPresent()) {
            OrderDto emaOrder = optionalOpenOrder.get();
            CreateNewOrder orderRequest = CreateNewOrder.builder()
                    .simulation(tradingStrategy.isSimulation())
                    .type(OrderType.MARKET)
                    .orderSide(OrderSide.SELL)
                    .market(Market.valueOf(tradingStrategy.getMarket()))
                    .positionSide(emaOrder.getPositionSide())
                    .baseAsset(tradingStrategy.getBaseAsset())
                    .quoteAsset(tradingStrategy.getQuoteAsset())
                    .price(candleStick.getClose())
                    .leverRate(emaOrder.getLeverage())
                    .exchange(Exchange.valueOf(tradingStrategy.getExchange()))
                    // la quantità la prendo dall'ordine che avevo aperto
                    .quantity(emaOrder.getExecutedQuantity())
                    .build();

            // Creo l’ordine di chiusura
            OrderDto closeOrder = orderService.closeOrder(orderRequest, tradingStrategy);

            // Chiudo il Trade
            tradeService.closeTrade(emaOrder, closeOrder);

            strategyAdditionalData.setLastCloseOrder(closeOrder);

            // Rimuovo l'ordine aperto dalla lista
            strategyAdditionalData.getOpenedOrder().remove(emaOrder);

            // Imposto i log su iteration
            if (iteration.getStrategyIterationLogList() == null || iteration.getStrategyIterationLogList().isEmpty()) {
                StrategyIterationLog strategyIterationLog = new StrategyIterationLog();
                strategyIterationLog.setOperationDone(StrategyIterationLog.OperationDone.CLOSED_ORDERS);
                iteration.setStrategyIterationLogList(new ArrayList<>());
                iteration.getStrategyIterationLogList().add(strategyIterationLog);
            } else {
                iteration.getStrategyIterationLogList().get(0)
                        .setOperationDone(StrategyIterationLog.OperationDone.CLOSED_ORDERS);
            }
            loggingService.appendLogMessage(iteration, message);
        }
    }

    /**
     * Verifica se esiste un ordine aperto.
     */
    public boolean thereIsOpenOrder(StrategyAdditionalData strategyAdditionalData) {
        return getOpenOrder(strategyAdditionalData).isPresent();
    }

    /**
     * Ritorna l’ordine aperto (se esiste).
     */
    public Optional<OrderDto> getOpenOrder(StrategyAdditionalData strategyAdditionalData) {
        if (strategyAdditionalData != null) {
            List<OrderDto> openedOrder = strategyAdditionalData.getOpenedOrder();
            if (openedOrder != null && !openedOrder.isEmpty()) {
                // Diamo per scontato che ci sia solo un ordine aperto
                return Optional.of(openedOrder.get(0));
            }
        }
        return Optional.empty();
    }

    // -------------------------------------------------------
    // Metodi "privati" di supporto alla creazione degli ordini
    // -------------------------------------------------------

    private CreateNewOrder createOrderRequest(
            TradingStrategy tradingStrategy,
            Decimal closePrice,
            PositionSide positionSide
    ) throws ParameterExtractorException {
        Optional<Integer> leverage = parameterExtractor.extractParam(tradingStrategy.getParams(), LEVERAGE);

        return CreateNewOrder.builder()
                .exchange(Exchange.valueOf(tradingStrategy.getExchange()))
                .baseAsset(tradingStrategy.getBaseAsset())
                .quoteAsset(tradingStrategy.getQuoteAsset())
                .orderSide(OrderSide.BUY)
                .positionSide(positionSide)
                .type(OrderType.MARKET)
                .leverRate(leverage.orElse(1))
                .quantity(quantityCalculationService.calculateBaseAssetQuantity(tradingStrategy, closePrice))
                .price(closePrice)
                .market(Market.valueOf(tradingStrategy.getMarket()))
                .simulation(tradingStrategy.isSimulation())
                .build();
    }


    private static void addOpenedOrderToStrategyAdditionalData(
            StrategyAdditionalData strategyAdditionalData,
            OrderDto order
    ) {
        if (strategyAdditionalData.getOpenedOrder() == null) {
            strategyAdditionalData.setOpenedOrder(new ArrayList<>());
        }
        strategyAdditionalData.getOpenedOrder().add(order);
    }


}


