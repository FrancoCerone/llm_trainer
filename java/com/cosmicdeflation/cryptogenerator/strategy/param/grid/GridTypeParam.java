package com.cosmicdeflation.cryptogenerator.strategy.param.grid;

import com.cosmicdeflation.cryptogenerator.strategy.param.AbstractGenericParam;

public class GridTypeParam extends AbstractGenericParam<GridType> {

    public GridTypeParam(String name, String description) {
        super(name, description);
    }

    @Override
    public GridType convertValueFromString(String stringValue) {
        return GridType.valueOf(stringValue);
    }
}
