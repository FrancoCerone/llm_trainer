package com.cosmicdeflation.cryptogenerator.strategy.param;

public class IntegerParam extends AbstractGenericParam<Integer> {

    public IntegerParam(String name, String description, boolean nullable) {
        super(name, description, nullable);
    }

    public IntegerParam(String name, String description) {
        super(name, description);
    }

    @Override
    public Integer convertValueFromString(String stringValue) {
        stringValue = stringValue.split("\\.")[0];
        return Integer.valueOf(stringValue);
    }
}
