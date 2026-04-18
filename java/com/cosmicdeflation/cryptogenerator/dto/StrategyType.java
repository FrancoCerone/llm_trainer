package com.cosmicdeflation.cryptogenerator.dto;

import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;

public enum StrategyType {

    GRID, 
    EMA_FAST_SLOW,
    DCA,
    MOMENTUM_CANDLESTICK,
    LLM_BUILT;

    public static StrategyType getType(TradingStrategy.Type type) {
        return StrategyType.valueOf(type.name());
    }
}
