package com.cosmicdeflation.cryptogenerator.strategy.grid;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.GridDto;
import com.cosmicdeflation.cryptogenerator.exception.GridNotFoundException;

import java.util.Comparator;
import java.util.List;

public class GridStrategyUtil {

    public static Decimal getMaxLowerPrice(List<GridDto> grids, Decimal price) {
        return grids.stream()
                .filter(grid -> grid.getLowerPrice().lessThan(price))
                .max(Comparator.comparing(GridDto::getLowerPrice))
                .orElseThrow(() ->
                        new GridNotFoundException(
                                String.format("Could not find a grid with lower price less than %s", price))
                )
                .getLowerPrice();
    }

    public static Decimal getMinUpperPrice(List<GridDto> grids, Decimal price) {
        return grids.stream()
                .filter(grid -> grid.getUpperPrice().greaterThan((price)))
                .min(Comparator.comparing(GridDto::getUpperPrice))
                .orElseThrow(() ->
                        new GridNotFoundException(
                                String.format("Could not find a grid with upper price greater than %s", price))
                )
                .getUpperPrice();
    }
}
