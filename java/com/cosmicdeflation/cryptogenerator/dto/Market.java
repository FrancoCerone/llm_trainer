package com.cosmicdeflation.cryptogenerator.dto;

public enum Market {
    SPOT("SPOT"),
    USDT_M("USDT_M");


    public final String name;

    Market(String name) {
        this.name = name;
    }
}
