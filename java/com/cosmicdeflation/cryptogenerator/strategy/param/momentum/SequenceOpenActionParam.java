package com.cosmicdeflation.cryptogenerator.strategy.param.momentum;

import com.cosmicdeflation.cryptogenerator.strategy.param.AbstractGenericParam;

public class SequenceOpenActionParam extends AbstractGenericParam<SequenceOpenAction> {

    public SequenceOpenActionParam(String name, String description, boolean nullable) {
        super(name, description, nullable);
    }

    @Override
    public SequenceOpenAction convertValueFromString(String stringValue) {
        return SequenceOpenAction.valueOf(stringValue);
    }
}
