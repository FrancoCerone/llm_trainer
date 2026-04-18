package com.cosmicdeflation.cryptogenerator.strategy.ema;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.OrderDto;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import static com.cosmicdeflation.cryptogenerator.executor.EmaIterationExecutor.*;

@Service
@Log4j2
public class EmaConditionService {

    @Autowired
    private EmaCalculationService calculationService;
    @Autowired
    private EmaLoggingService loggingService;

    /**
     * Verifica se il profitto supera una certa percentuale (take profit ridotta).
     */
    public boolean profitIsGreaterThanPercentage(Optional<OrderDto> optionalOpenOrder, IterationAdditionalData iterationAdditionalData, StrategyIteration iteration) {

        if (optionalOpenOrder.isPresent()) {
            OrderDto openOrder = optionalOpenOrder.get();
            Decimal closingPriceOnOrder = openOrder.getPrice();
            Decimal actualClosingPrice = Decimal.valueOf(iterationAdditionalData.getClosingPrice());
            Decimal profitOrLoss = calculationService.getGrossProfitOrLoss(
                    openOrder.getPositionSide(),
                    closingPriceOnOrder,
                    actualClosingPrice
            );

            if (profitOrLoss.greaterThan(Decimal.ZERO)) {

                // percentuale di profitto = (profitOrLoss * 100) / actualClosingPrice
                // actualClosingPrice : 100 = profitOrLoss : x

                Decimal profitPercentage = profitOrLoss
                        .multiply(Decimal.valueOf(100))
                        .divide(actualClosingPrice);

                // Take profit ridotto
                StrategyEvent strategyEvent = iterationAdditionalData
                        .getStrategyEvents()
                        .get(TAKE_PROFIT_STOP_LOSS_REDUCED_EVENT);
                Decimal reducedTakeProfit =
                        (Decimal) strategyEvent.getValues().get(REDUCED_TAKE_PROFIT_PERCENTAGE);

                if (profitPercentage.greaterThan(reducedTakeProfit)) {

                    String message = "It's time to close operation: "
                            + "-> openOrder.getOriginalQuantity():" + openOrder.getOriginalQuantity()
                            + " -> actual price: " + actualClosingPrice
                            + " p&l: -> " + profitOrLoss
                            + " p&l Percentage: -> " + profitPercentage
                            + "reducedTakeProfit -> " + reducedTakeProfit;

                    loggingService.appendLogMessage(iteration, message);
                    return true;
                }
            }
            return false;

        }
        return false;


    }

    /**
     * Verifica se la perdita supera una certa percentuale (stop loss ridotto).
     */
    public boolean lossIsGreaterThanPercentage(
            StrategyAdditionalData strategyAdditionalData,
            IterationAdditionalData iterationAdditionalData,
            StrategyIteration iteration
    ) {
        Optional<OrderDto> optionalOpenOrder = getOpenOrder(strategyAdditionalData);

        if (optionalOpenOrder.isPresent()) {
            OrderDto openOrder = optionalOpenOrder.get();
            Decimal closingPriceOnOrder = openOrder.getPrice();
            Decimal actualClosingPrice = Decimal.valueOf(iterationAdditionalData.getClosingPrice());
            Decimal profitOrLoss = calculationService.getGrossProfitOrLoss(
                    openOrder.getPositionSide(),
                    closingPriceOnOrder,
                    actualClosingPrice
            );

            if (profitOrLoss.lessThan(Decimal.ZERO)) {
                // percentuale di loss = (|profitOrLoss| * 100) / actualClosingPrice
                Decimal lossPercentage = profitOrLoss
                        .multiply(Decimal.valueOf(100))
                        .divide(actualClosingPrice)
                        .abs();

                // Stop loss ridotto
                StrategyEvent strategyEvent = iterationAdditionalData
                        .getStrategyEvents()
                        .get(TAKE_PROFIT_STOP_LOSS_REDUCED_EVENT);
                Decimal reducedStopLoss =
                        (Decimal) strategyEvent.getValues().get(REDUCED_STOP_LOSS_PERCENTAGE);

                if (lossPercentage.greaterThan(reducedStopLoss)) {
                    String message = "It's time to close operation: "
                            + openOrder.getOriginalQuantity()
                            + " -> actual price: " + actualClosingPrice
                            + " p&l: -> -" + lossPercentage + "%";
                    loggingService.appendLogMessage(iteration, message);
                    log.debug(message);
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    public Optional<OrderDto> getOpenOrder(StrategyAdditionalData strategyAdditionalData) {
        // TODO: recuperare dal trade!
        if (strategyAdditionalData != null) {
            List<OrderDto> openedOrder = strategyAdditionalData.getOpenedOrder();
            if (openedOrder != null && !openedOrder.isEmpty()) {
                // TODO: diamo per scontato che ci si solo un ordine aperto!!!!
                return Optional.of(openedOrder.get(0));
            }
        }
        return Optional.empty();
    }
}


