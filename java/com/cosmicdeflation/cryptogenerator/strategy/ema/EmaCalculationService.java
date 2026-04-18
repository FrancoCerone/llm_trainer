package com.cosmicdeflation.cryptogenerator.strategy.ema;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.OrderDto;
import com.cosmicdeflation.cryptogenerator.dto.PositionSide;
import org.springframework.stereotype.Service;

@Service
public class EmaCalculationService {

    /**
     * Calcola il profit/loss in quote asset.
     */
    public Decimal getQuoteAssetProfitOrLoss(
            IterationAdditionalData iterationAdditionalData,
            OrderDto emaOrder
    ) {
        Decimal baseProfitOrLoss = getBaseAssetProfitOrLoss(iterationAdditionalData, emaOrder);
        return baseProfitOrLoss.multiply(
                new Decimal(iterationAdditionalData.getClosingPrice())
        );
    }

    /**
     * Calcola il profit/loss in base asset.
     */
    public Decimal getBaseAssetProfitOrLoss(
            IterationAdditionalData iterationAdditionalData,
            OrderDto emaOrder
    ) {
        // quanto valeva il base asset al momento dell'apertura del trade
        Decimal closingPriceOnOrder = emaOrder.getPrice();
        // Prezzo dell’asset attuale
        Decimal actualClosingPrice = Decimal.valueOf(iterationAdditionalData.getClosingPrice());

        Decimal grossProfit = getGrossProfitOrLoss(
                emaOrder.getPositionSide(), closingPriceOnOrder, actualClosingPrice
        );

        // Quantità di base asset
        Decimal amountOfOpenPosition = emaOrder.getExecutedQuantity();

        // (grossProfit * amountOfOpenPosition) / actualClosingPrice
        return grossProfit.multiply(amountOfOpenPosition).divide(actualClosingPrice);
    }

    /**
     * Calcola la differenza "lorda" tra prezzo di entrata e prezzo attuale.
     */
    public Decimal getGrossProfitOrLoss(
            PositionSide positionSide,
            Decimal closingPriceOnOrder,
            Decimal actualClosingPrice
    ) {
        if (positionSide.equals(PositionSide.LONG)) {
            return actualClosingPrice.subtract(closingPriceOnOrder);
        } else if (positionSide.equals(PositionSide.SHORT)) {
            return closingPriceOnOrder.subtract(actualClosingPrice);
        }
        return Decimal.ZERO;
    }

    /**
     * Verifica se la differenza fra due valori supera una data percentuale.
     */
    public boolean isDifferenceGreaterThanPercentage(
            Decimal biggestValue,
            Decimal smallestValue,
            Decimal differenceInPercentage
    ) {
        if (biggestValue.lessThan(smallestValue)) {
            return false;
        }
        Decimal difference = biggestValue.subtract(smallestValue);
        // Calcolo la percentuale: (difference * 100) / biggestValue
        Decimal percentage = difference.multiply(new Decimal(100))
                .divide(biggestValue);
        return percentage.greaterThan(differenceInPercentage);
    }
}


