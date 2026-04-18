package com.cosmicdeflation.cryptogenerator.factory;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.entity.Grid;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class GeometricGridFactory implements GridFactory {

    @Override
    public List<Grid> create(Decimal lowerPrice, Decimal upperPrice, Integer numberOfGrids) {

        List<Grid> grids = new ArrayList<>();

        if (numberOfGrids <= 0 || lowerPrice == null || upperPrice == null || lowerPrice.greaterOrEqualTo(upperPrice)) {
            return grids;
        }

        double currentLower = lowerPrice.doubleValue();
        double currentUpper = upperPrice.doubleValue();
        double multiplier = Math.pow(currentUpper / currentLower, 1.0 / (numberOfGrids));


        for (int i=0; i< numberOfGrids; i++) {
            currentUpper = currentLower * multiplier;
            grids.add(Grid.builder()
                    .lowerPrice(Decimal.valueOf(currentLower))
                    .upperPrice(Decimal.valueOf(currentUpper))
                    .build());
            currentLower = currentUpper;
        }
        return grids;
    }
}
