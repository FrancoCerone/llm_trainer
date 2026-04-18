package com.cosmicdeflation.cryptogenerator.dto;

import com.cosmicdeflation.cryptogenerator.strategy.param.grid.GridType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class GridStrategyDto extends TradingStrategyDto {

    Integer gridId;
    GridType gridType;
    Decimal lowerPrice;
    Decimal upperPrice;
    Integer grids;
}
