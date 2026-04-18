package com.cosmicdeflation.cryptogenerator.factory;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.entity.Grid;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ArithmeticGridFactory implements GridFactory {

    @Override
    public List<Grid> create(Decimal lowerPrice, Decimal upperPrice, Integer numberOfGrids) {

        List<Grid> grids = new ArrayList<>();

        if (numberOfGrids <= 0 || lowerPrice == null || upperPrice == null || lowerPrice.greaterOrEqualTo(upperPrice)) {
            return grids;
        }

        Decimal totalPriceWidth = upperPrice.subtract(lowerPrice);
        Decimal gridPriceWidth = totalPriceWidth.divide(Decimal.valueOf(numberOfGrids));


        Decimal currentGridLowerPrice = lowerPrice;
        Decimal currentGridUpperPrice = currentGridLowerPrice.add(gridPriceWidth);
        while(upperPrice.subtract(currentGridUpperPrice).greaterThan(Decimal.ZERO)) {
            currentGridUpperPrice = currentGridLowerPrice.add(gridPriceWidth);
            grids.add(Grid.builder()
                    .lowerPrice(currentGridLowerPrice)
                    .upperPrice(currentGridUpperPrice)
                    .build());
            currentGridLowerPrice = currentGridUpperPrice;
        }
        return grids;
    }
}
