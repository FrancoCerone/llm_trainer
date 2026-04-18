package com.cosmicdeflation.cryptogenerator.dto;

public enum Exchange {
    BINANCE("BINANCE"),
    HUOBI("HUOBI");


    public final String name;

    Exchange(String name) {
        this.name = name;
    }
}
