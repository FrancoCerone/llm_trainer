package com.cosmicdeflation.cryptogenerator.dto;

import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.function.Predicate;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IterationProfitAndLossDto {
    private Decimal baseAssetAmount;
    private Decimal baseFeeAmount;
    private Decimal quoteAssetAmount;
    private Decimal quoteFeeAmount;
    private Decimal pnlAssetAmount;
    private Decimal pnlAssetFeeAmount;
    private Date iterationDate;

    public static Predicate<IterationProfitAndLossDto> baseAssetAmountIs(Decimal baseAssetAmount) {
        return pnl -> pnl.getBaseAssetAmount().equalTo(baseAssetAmount);
    }

    public static Predicate<IterationProfitAndLossDto> baseFeeAmountIs(Decimal baseFeeAmount) {
        return pnl -> pnl.getBaseFeeAmount().equalTo(baseFeeAmount);
    }

    public static Predicate<IterationProfitAndLossDto> quoteAssetAmountIs(Decimal quoteAssetAmount) {
        return pnl -> pnl.getQuoteAssetAmount().equalTo(quoteAssetAmount);
    }

    public static Predicate<IterationProfitAndLossDto> quoteFeeAmountIs(Decimal quoteFeeAmount) {
        return pnl -> pnl.getQuoteFeeAmount().equalTo(quoteFeeAmount);
    }

    public static Predicate<IterationProfitAndLossDto> iterationDateIs(String iterationDate) {
        return pnl -> DateUtils.convertDateToString(pnl.getIterationDate()).equals(iterationDate);
    }

    public static Predicate<IterationProfitAndLossDto> iterationDateIs(Date iterationDate) {
        return pnl -> pnl.getIterationDate().compareTo(iterationDate) == 0;
    }

    public static Predicate<IterationProfitAndLossDto> iterationDateIsAfter(Date iterationDate) {
        return pnl -> pnl.getIterationDate().compareTo(iterationDate) > 0;
    }

    public static Predicate<IterationProfitAndLossDto> iterationDateIsAfterOrEqualTo(Date iterationDate) {
        return pnl -> pnl.getIterationDate().compareTo(iterationDate) >= 0;
    }

    public static Predicate<IterationProfitAndLossDto> iterationDateIsBefore(Date iterationDate) {
        return pnl -> pnl.getIterationDate().compareTo(iterationDate) < 0;
    }

    public static Predicate<IterationProfitAndLossDto> iterationDateIsBeforeOrEqualTo(Date iterationDate) {
        return pnl -> pnl.getIterationDate().compareTo(iterationDate) <= 0;
    }

    public static Predicate<IterationProfitAndLossDto> pnlIs(
            Date iterationDate,
            Decimal baseAssetAmount,
            Decimal baseFeeAmount,
            Decimal quoteAssetAmount,
            Decimal quoteFeeAmount
    ) {
        return iterationDateIs(iterationDate)
                .and(baseAssetAmountIs(baseAssetAmount))
                .and(baseFeeAmountIs(baseFeeAmount))
                .and(quoteAssetAmountIs(quoteAssetAmount))
                .and(quoteFeeAmountIs(quoteFeeAmount));
    }
}
