package com.cosmicdeflation.cryptogenerator.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class TradingStrategyNotFoundException extends RuntimeException {
    public TradingStrategyNotFoundException(Integer strategyId) {
        super(String.format("Trading strategy id=%d not found", strategyId));
    }
}