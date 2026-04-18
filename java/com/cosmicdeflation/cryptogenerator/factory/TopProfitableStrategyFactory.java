package com.cosmicdeflation.cryptogenerator.factory;

import com.cosmicdeflation.cryptogenerator.dto.response.TopProfitableStrategyDto;
import com.cosmicdeflation.cryptogenerator.entity.TopProfitableStrategyViewEntity;

public class TopProfitableStrategyFactory {

    private TopProfitableStrategyFactory() {
    }

    public static TopProfitableStrategyDto create(TopProfitableStrategyViewEntity source) {
        if (source == null) {
            return null;
        }

        return TopProfitableStrategyDto.builder()
                .strategyId(source.getStrategyId())
                .strategyName(source.getStrategyName())
                .strategyType(source.getStrategyType())
                .baseAsset(source.getBaseAsset())
                .baseAssetAmount(source.getBaseAssetAmount())
                .quoteAsset(source.getQuoteAsset())
                .quoteAssetAmount(source.getQuoteAssetAmount())
                .profitAndLossCurrency(source.getProfitAndLossCurrency())
                .exchange(source.getExchange())
                .market(source.getMarket())
                .intervalType(source.getIntervalType())
                .startDate(source.getStartDate())
                .endDate(source.getEndDate())
                .takeProfit(source.getTakeProfit())
                .stopLoss(source.getStopLoss())
                .params(source.getParams())
                .simulation(source.getSimulation())
                .initialPnlAssetAmount(source.getInitialPnlAssetAmount())
                .finalPnlAssetAmount(source.getFinalPnlAssetAmount())
                .finalPnlAssetFeeAmount(source.getFinalPnlAssetFeeAmount())
                .calculatedPnl(source.getCalculatedPnl())
                .calculatedPnlPercentage(source.getCalculatedPnlPercentage())
                .build();
    }
}
