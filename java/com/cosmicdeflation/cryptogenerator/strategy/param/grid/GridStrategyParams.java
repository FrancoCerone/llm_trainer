package com.cosmicdeflation.cryptogenerator.strategy.param.grid;

import com.cosmicdeflation.cryptogenerator.dto.StrategyType;
import com.cosmicdeflation.cryptogenerator.strategy.param.DecimalParam;
import com.cosmicdeflation.cryptogenerator.strategy.param.IntegerParam;
import com.cosmicdeflation.cryptogenerator.strategy.param.StrategyParam;

public class GridStrategyParams implements StrategyParam {
    public static final GridTypeParam GRID_TYPE = new GridTypeParam(
            "GRID_TYPE",
            "Type of the grids"
    );
    public static final IntegerParam GRIDS = new IntegerParam(
            "NUMBER_OF_GRIDS",
            "number of grids"
    );
    public static final DecimalParam LOWER_PRICE = new DecimalParam(
            "LOWER_PRICE",
            "Lower price range of the grid strategy",
            true
    );
    // LOWER_PRICE_PERCENTAGE set to zero means that the lower price is equal to the minimum price
    public static final DecimalParam LOWER_PRICE_PERCENTAGE = new DecimalParam(
            "LOWER_PRICE_PERCENTAGE",
            "The lower price will be set as (minimum price + minimum price * LOWER_PRICE_PERCENTAGE)",
            true
    );
    public static final DecimalParam UPPER_PRICE = new DecimalParam(
            "UPPER_PRICE",
            "Upper price range of the grid strategy",
            true);
    // UPPER_PRICE_PERCENTAGE set to zero means that the upper price is equal to the maximum price
    public static final DecimalParam UPPER_PRICE_PERCENTAGE = new DecimalParam(
            "UPPER_PRICE_PERCENTAGE",
            "The upper price will be set as (maximum price - maximum price * UPPER_PRICE_PERCENTAGE)",
            true
    );

    @Override
    public StrategyType getType() {
        return StrategyType.GRID;
    }
}
