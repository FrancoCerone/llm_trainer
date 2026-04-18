package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.exception.BadRequestException;

public class StrategyValidationException extends BadRequestException {

    public StrategyValidationException(String message) {
        super(message);
    }

    public StrategyValidationException(String message, Exception e) {
        super(message, e);
    }
}
