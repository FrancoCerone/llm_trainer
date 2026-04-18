package com.cosmicdeflation.cryptogenerator.strategy.param;

public class BooleanParam extends AbstractGenericParam<Boolean> {

    public BooleanParam(String name, String description) {
        super(name, description);
    }

    public BooleanParam(String name, String description, boolean nullalbe) {
        super(name, description, nullalbe);
    }

    @Override
    public Boolean convertValueFromString(String stringValue) {
        return Boolean.valueOf(stringValue);
    }
}

