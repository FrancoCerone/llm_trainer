package com.cosmicdeflation.cryptogenerator.strategy.param.grid;

import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.strategy.param.AbstractGenericParam;

public class IntervalTypeParam extends AbstractGenericParam<IntervalType> {

    public IntervalTypeParam(String name, String description, boolean nullable) {
        super(name, description, nullable);
    }

    public IntervalTypeParam(String name, String description) {
        super(name, description);
    }

    @Override
    public IntervalType convertValueFromString(String stringValue) {
        return IntervalType.valueOf(stringValue);
    }
}

