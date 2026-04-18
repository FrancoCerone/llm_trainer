package com.cosmicdeflation.cryptogenerator.dto.response;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopProfitableStrategyDto {

    /**
     * Exposed to clients for correlation; UI should not display raw ids.
     */
    private Integer strategyId;
    private String strategyName;
    private String strategyType;
    private String baseAsset;
    private Decimal baseAssetAmount;
    private String quoteAsset;
    private Decimal quoteAssetAmount;
    private String profitAndLossCurrency;
    private String exchange;
    private String market;
    private String intervalType;
    private Date startDate;
    private Date endDate;
    private Decimal takeProfit;
    private Decimal stopLoss;
    private Map<String, Object> params;
    private Boolean simulation;
    private Decimal initialPnlAssetAmount;
    private Decimal finalPnlAssetAmount;
    private Decimal finalPnlAssetFeeAmount;
    private Decimal calculatedPnl;
    private Decimal calculatedPnlPercentage;
}
