package com.cosmicdeflation.cryptogenerator.exchange.impl;

public class ExchangeApiException extends Exception {
    public ExchangeApiException(String message, Exception e) {
        super(message, e);
    }

    public ExchangeApiException(String message) {
        super(message);
    }
}
