package com.cosmicdeflation.cryptogenerator.specification;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@Builder
public class ProfitAndLossFilterCriteria {
    private Integer id;

    private Date iterationDate;
    private Date iterationDateGreaterThan;
    private Date iterationDateLessThan;
    private Date iterationDateGreaterThanOrEqualsTo;


    private Decimal baseAssetAmount;
    private Decimal baseFeeAmount;
    private Decimal quoteAssetAmount;
    private Decimal quoteFeeAmount;
    private Decimal pnlAssetAmount;
    private Decimal pnlAssetFeeAmount;
    private Integer tradingStrategyId;


}
