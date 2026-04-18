package com.cosmicdeflation.cryptogenerator.strategy.param;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;

public class DecimalParam extends AbstractGenericParam<Decimal> {

    public DecimalParam(String name, String description, boolean nullable) {
        super(name, description, nullable);
    }

    public DecimalParam(String name, String description) {
        super(name, description);
    }

    @Override
    public Decimal convertValueFromString(String stringValue) {
        return new Decimal(stringValue);
    }
}

