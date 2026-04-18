package com.cosmicdeflation.cryptogenerator.strategy.param;

public class StringParam extends AbstractGenericParam<String> {

    public StringParam(String name, String description) {
        super(name, description);
    }

    public StringParam(String name, String description, boolean nullable) {
        super(name, description, nullable);
    }

    @Override
    public String convertValueFromString(String stringValue) {
        return stringValue;
    }
}

