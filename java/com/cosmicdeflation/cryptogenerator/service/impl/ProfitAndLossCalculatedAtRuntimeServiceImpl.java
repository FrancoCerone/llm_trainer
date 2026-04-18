package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.SymbolDto;
import com.cosmicdeflation.cryptogenerator.dto.response.PnlSummaryDto;
import com.cosmicdeflation.cryptogenerator.dto.response.ProfitAndLossDto;
import com.cosmicdeflation.cryptogenerator.entity.IterationProfitAndLoss;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.AssetConverterException;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exception.BadRequestException;
import com.cosmicdeflation.cryptogenerator.exception.ProfitAndLossException;
import com.cosmicdeflation.cryptogenerator.exchange.impl.SymbolNotFoundException;
import com.cosmicdeflation.cryptogenerator.factory.OrderFactory;
import com.cosmicdeflation.cryptogenerator.factory.ProfitAndLossFactory;
import com.cosmicdeflation.cryptogenerator.service.CandleStickService;
import com.cosmicdeflation.cryptogenerator.service.ProfitAndLossService;
import com.cosmicdeflation.cryptogenerator.service.ResourceAccessService;
import com.cosmicdeflation.cryptogenerator.service.TradeService;
import com.cosmicdeflation.cryptogenerator.specification.OrderFilterCriteria;
import com.cosmicdeflation.cryptogenerator.strategy.util.StrategyUtil;
import com.cosmicdeflation.cryptogenerator.utils.AssetConverterUtils;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import com.cosmicdeflation.cryptogenerator.utils.IntervalUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Stream;

import static com.cosmicdeflation.cryptogenerator.dto.IterationProfitAndLossDto.iterationDateIsAfterOrEqualTo;
import static com.cosmicdeflation.cryptogenerator.dto.OrderDto.timeOfCreationIsBetween;
import static com.cosmicdeflation.cryptogenerator.dto.OrderDto.timeOfLastUpdateIsBetween;
import static java.util.Objects.nonNull;

@Log4j2
@Service
public class ProfitAndLossCalculatedAtRuntimeServiceImpl implements ProfitAndLossService {

    ResourceAccessService resourceAccessService;

    TradeService tradeService;

    CandleStickService candleStickService;

    StrategyUtil strategyUtil;


    public ProfitAndLossCalculatedAtRuntimeServiceImpl(
            ResourceAccessService resourceAccessService,
            TradeService tradeService,
            CandleStickService candleStickService,
            StrategyUtil strategyUtil) {
        this.resourceAccessService = resourceAccessService;
        this.tradeService = tradeService;
        this.candleStickService = candleStickService;
        this.strategyUtil = strategyUtil;
    }

    @Override
    public ProfitAndLossDto getProfitAndLoss(Integer strategyId, Date fromDate, Date toDate, String pnlAsset, Optional<IterationProfitAndLoss> lastCalculatedProfitAndLoss) throws ProfitAndLossException {
        try {
            TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(strategyId);
            Decimal tradingStrategyBaseAssetAmount = tradingStrategy.getBaseAssetAmount();
            String tradingStrategyBaseAsset = tradingStrategy.getBaseAsset();
            Decimal tradingStrategyQuoteAssetAmount = tradingStrategy.getQuoteAssetAmount();
            String tradingStrategyQuoteAsset = tradingStrategy.getQuoteAsset();
            pnlAsset = nonNull(pnlAsset) ? pnlAsset : tradingStrategy.getProfitAndLossCurrency();
            SymbolDto strategySymbol = SymbolDto.builder()
                    .baseAsset(tradingStrategyBaseAsset)
                    .quoteAsset(tradingStrategyQuoteAsset)
                    .build();
            Date tradingStrategyStartDate = tradingStrategy.getStartDate();
            Date tradingStrategyEndDate = tradingStrategy.getEndDate();
            IntervalType intervalType = tradingStrategy.getIntervalType();


            Date endDate = Optional.ofNullable(toDate).orElse(Optional.ofNullable(tradingStrategyEndDate).orElse(DateUtils.getUtcNow()));
            if (endDate.compareTo(DateUtils.getUtcNow()) > 0) {
                endDate = DateUtils.getUtcNow();
            }
            //TODO: non recupeare tutti gli ordini ma soltanto quelli con time necessario
            List<OrderDto> orders = fetchOrders(tradingStrategy, endDate);

            //Per calcolare di quale simbolo prendere la candlestick bisogna testare qual esiste.
            //trading EGLD/BTC convertTo EUR devo controllare se esiste EGLD/EUR oppure EUR/EGLD
            //se sto convertendo in baseAsset o quoteAsset non importa testare.
            List<SymbolDto> symbolDtos = buildSymbolList(pnlAsset, tradingStrategy, tradingStrategy.getBaseAsset(), tradingStrategy.getQuoteAsset(), tradingStrategy.getProfitAndLossCurrency());


            Date startDate;
            if (lastCalculatedProfitAndLoss.isPresent()) {
                startDate = lastCalculatedProfitAndLoss.get().getIterationDate();
            } else {
                startDate = tradingStrategyStartDate;
            }

            Date endDAte = IntervalUtils.addTime(tradingStrategyStartDate, intervalType);
            List<CandleStickDto> candleSticksToCalculateInitial = getCandleSticksBySymbols(tradingStrategy, tradingStrategy.getStartDate(), endDAte, symbolDtos);


            Decimal initialBaseAssetAmountConvertedToPnlAsset = AssetConverterUtils.convert(Collections.emptyList(), candleSticksToCalculateInitial, tradingStrategyStartDate, tradingStrategyBaseAssetAmount, tradingStrategyBaseAsset, pnlAsset);
            Decimal initialQuoteAssetAmountConvertedToPnlAsset = AssetConverterUtils.convert(Collections.emptyList(), candleSticksToCalculateInitial, tradingStrategyStartDate, tradingStrategyQuoteAssetAmount, tradingStrategyQuoteAsset, pnlAsset);
            Decimal initialPnlAssetAmount = initialBaseAssetAmountConvertedToPnlAsset.add(initialQuoteAssetAmountConvertedToPnlAsset);

            IterationProfitAndLossDto currentIterationProfitAndLoss = calculateCurrentIterationProfitAndLoss(lastCalculatedProfitAndLoss, tradingStrategyBaseAssetAmount, tradingStrategyQuoteAssetAmount, initialPnlAssetAmount, startDate);


            List<IterationProfitAndLossDto> iterations = new ArrayList<>();

            // se è vuoto dobbiamo iniziare a clcolarlo dall'inizioe
            // se c'è lo calcoliamo dal successivo
            Date iterationDate = lastCalculatedProfitAndLoss.isPresent() ?
                    IntervalUtils.addTime(lastCalculatedProfitAndLoss.get().getIterationDate(), tradingStrategy.getIntervalType())
                    : tradingStrategy.getStartDate();

            while (iterationDate.compareTo(endDate) <= 0) {

                Date startIterationDate = iterationDate;
                Date endIterationDate = DateUtils.addSeconds(iterationDate, intervalType.milliseconds());

                List<OrderDto> iterationLimitOrders = orders.stream()
                        .filter(timeOfLastUpdateIsBetween(startIterationDate, endIterationDate))
                        .filter(o -> o.getType().equals(OrderType.LIMIT))
                        .toList();

                List<OrderDto> iterationMarketOrders = orders.stream()
                        .filter(timeOfCreationIsBetween(startIterationDate, endIterationDate))
                        .filter(o -> o.getType().equals(OrderType.MARKET))
                        .toList();

                List<OrderDto> iterationOrder = Stream.concat(iterationLimitOrders.stream(), iterationMarketOrders.stream()).toList();
                List<TradeDto> tradesForClosingOrders = tradeService.getTradesByCloseOrders(iterationOrder);

                List<CandleStickDto> candleSticks = getCandleSticksBySymbols(tradingStrategy, iterationDate, endIterationDate, symbolDtos);
                currentIterationProfitAndLoss = ProfitAndLossFactory.create(currentIterationProfitAndLoss, iterationDate, iterationOrder, tradesForClosingOrders, candleSticks, strategySymbol, pnlAsset);
                if (fromDate == null || currentIterationProfitAndLoss.getIterationDate().compareTo(fromDate) >= 0) {
                    iterations.add(currentIterationProfitAndLoss);
                }

                iterationDate = endIterationDate;
            }

            if (!startDate.equals(tradingStrategyStartDate)) {
                iterations = iterations.stream()
                        .filter(iterationDateIsAfterOrEqualTo(startDate))
                        .toList();
            }

            return ProfitAndLossDto.builder()
                    .initialBaseAssetAmount(tradingStrategy.getBaseAssetAmount())
                    .baseAsset(tradingStrategyBaseAsset)
                    .initialQuoteAssetAmount(tradingStrategy.getQuoteAssetAmount())
                    .quoteAsset(tradingStrategyQuoteAsset)
                    .initialPnlAssetAmount(initialPnlAssetAmount)
                    .pnlAsset(pnlAsset)
                    .iterations(iterations)
                    .build();

        } catch (SymbolNotFoundException e) {
            log.error(e.getMessage());
            throw new ProfitAndLossException("During ProfitAndLoss calculation calculation symbol not found", e);
        } catch (AssetServiceException e) {
            log.error(e.getMessage());
            throw new ProfitAndLossException("During ProfitAndLoss calculation AssetService gone in Error!", e);
        } catch (AssetConverterException e) {
            log.error(e.getMessage());
            throw new ProfitAndLossException("During ProfitAndLoss calculation Convertion gone in Error!" + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error occurred: {}. Stack trace: ", e.getMessage(), e);
            throw new ProfitAndLossException("Unexpected error calculating profit and loss: " + e.getMessage(), e);
        }

    }

    private IterationProfitAndLossDto calculateCurrentIterationProfitAndLoss(Optional<IterationProfitAndLoss> lastCalculatedProfitAndLoss, Decimal tradingStrategyBaseAssetAmount, Decimal tradingStrategyQuoteAssetAmount, Decimal initialPnlAssetAmount, Date startDate) {
        IterationProfitAndLossDto currentIterationProfitAndLoss;
        if (lastCalculatedProfitAndLoss.isPresent()) {
            IterationProfitAndLoss iterationProfitAndLoss = lastCalculatedProfitAndLoss.get();
            currentIterationProfitAndLoss = IterationProfitAndLossDto.builder()
                    .baseAssetAmount(iterationProfitAndLoss.getBaseAssetAmount())
                    .quoteAssetAmount(iterationProfitAndLoss.getQuoteAssetAmount())
                    .baseFeeAmount(iterationProfitAndLoss.getBaseFeeAmount())
                    .quoteFeeAmount(iterationProfitAndLoss.getQuoteFeeAmount())
                    .pnlAssetAmount(iterationProfitAndLoss.getPnlAssetAmount())
                    .pnlAssetFeeAmount(iterationProfitAndLoss.getPnlAssetFeeAmount())
                    .iterationDate(iterationProfitAndLoss.getIterationDate())
                    .build();
        } else {
            currentIterationProfitAndLoss = IterationProfitAndLossDto.builder()
                    .baseAssetAmount(tradingStrategyBaseAssetAmount)
                    .quoteAssetAmount(tradingStrategyQuoteAssetAmount)
                    .baseFeeAmount(Decimal.ZERO)
                    .quoteFeeAmount(Decimal.ZERO)
                    .pnlAssetAmount(initialPnlAssetAmount)
                    .pnlAssetFeeAmount(Decimal.ZERO)
                    .iterationDate(startDate)
                    .build();
        }
        return currentIterationProfitAndLoss;
    }

    private List<OrderDto> fetchOrders(TradingStrategy tradingStrategy, Date endDate) {
        OrderFilterCriteria limitCriteria = OrderFilterCriteria.builder()
                .tradingStrategy(tradingStrategy)
                .type(Order.Type.LIMIT)
                .statusIn(Order.profitAndLossReadyStatusList())
                .timeOfLastUpdateLessThanOrEqualTo(endDate)
                .build();
        List<OrderDto> limitOrders = resourceAccessService.findOrders(limitCriteria).stream()
                .map(OrderFactory::create)
                .toList();

        OrderFilterCriteria marketCriteria = OrderFilterCriteria.builder()
                .tradingStrategy(tradingStrategy)
                .type(Order.Type.MARKET)
                .statusIn(Order.profitAndLossReadyStatusList())
                .timeOfCreationLessThanOrEqualTo(endDate)
                .build();
        List<OrderDto> marketOrders = resourceAccessService.findOrders(marketCriteria).stream()
                .map(OrderFactory::create)
                .toList();

        return Stream.concat(limitOrders.stream(), marketOrders.stream()).toList();
    }

    private List<SymbolDto> buildSymbolList(String pnlAsset, TradingStrategy tradingStrategy, String tradingStrategyBaseAsset, String tradingStrategyQuoteAsset, String profitAndLossCurrency) throws AssetServiceException, SymbolNotFoundException {
        List<SymbolDto> allowableSymbols = strategyUtil.buildAllowableSymbolList(tradingStrategy);
        if (!strategyUtil.containsAsset(allowableSymbols, pnlAsset)) {
            List<String> allowableAssetToConvert = List.of(tradingStrategyBaseAsset, tradingStrategyQuoteAsset, profitAndLossCurrency);
            String message = "Invalid symbol " + pnlAsset + "." +
                    " Allowed values are " + String.join(", ", allowableAssetToConvert);
            throw new BadRequestException(message);
        }
        return strategyUtil.buildSymbolList(tradingStrategy);
    }


    private List<CandleStickDto> getCandleSticksBySymbols(TradingStrategy tradingStrategy, Date startDate, Date endDate, List<SymbolDto> symbols) throws ProfitAndLossException {
        List<CandleStickDto> candleSticks = new ArrayList<>();
        for (SymbolDto symbol : symbols) {
            try {
                Exchange exchange = Exchange.valueOf(tradingStrategy.getExchange());
                Market market = Market.valueOf(tradingStrategy.getMarket());
                IntervalType intervalType = IntervalType.valueOf(tradingStrategy.getIntervalType().name());

                candleSticks.addAll(
                        candleStickService.getCandleSticksBySymbol(startDate, endDate, symbol, exchange, market, intervalType));
            } catch (AssetServiceException e) {
                log.error("Can't retrieve Candlesticks from service: {}", e.getMessage(), e);
                throw new ProfitAndLossException(e.getMessage(), e);
            }
        }
        return candleSticks;
    }

    @Override
    public PnlSummaryDto getPnlSummary(Integer strategyId, String convertToAsset) throws ProfitAndLossException {
        // Ottieni tutti i dati PNL dalla strategia (senza limitazioni di date)
        ProfitAndLossDto pnlData = getProfitAndLoss(strategyId, null, null, convertToAsset, Optional.empty());

        List<IterationProfitAndLossDto> iterations = pnlData.getIterations();
        String pnlAsset = pnlData.getPnlAsset();
        Decimal initialPnlAssetAmount = pnlData.getInitialPnlAssetAmount();

        // Caso: lista vuota - PNL = 0
        if (iterations == null || iterations.isEmpty()) {
            return PnlSummaryDto.builder()
                    .pnlAsset(pnlAsset)
                    .initialPnlAssetAmount(initialPnlAssetAmount)
                    .finalPnlAssetAmount(initialPnlAssetAmount)
                    .finalPnlAssetFeeAmount(Decimal.ZERO)
                    .calculatedPnl(Decimal.ZERO)
                    .build();
        }

        // Recupera la prima e l'ultima iterazione
        IterationProfitAndLossDto firstIteration = iterations.get(0);
        IterationProfitAndLossDto lastIteration = iterations.get(iterations.size() - 1);

        Decimal firstPnlAssetAmount = firstIteration.getPnlAssetAmount();
        Decimal lastPnlAssetAmount = lastIteration.getPnlAssetAmount();
        Decimal lastPnlAssetFeeAmount = lastIteration.getPnlAssetFeeAmount();

        // Calcola il PNL: ultimo.pnlAssetAmount - primo.pnlAssetAmount - ultimo.pnlAssetFeeAmount
        Decimal calculatedPnl = lastPnlAssetAmount
                .subtract(firstPnlAssetAmount)
                .subtract(lastPnlAssetFeeAmount);

        return PnlSummaryDto.builder()
                .pnlAsset(pnlAsset)
                .initialPnlAssetAmount(firstPnlAssetAmount)
                .finalPnlAssetAmount(lastPnlAssetAmount)
                .finalPnlAssetFeeAmount(lastPnlAssetFeeAmount)
                .calculatedPnl(calculatedPnl)
                .build();
    }

}
