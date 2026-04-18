package com.cosmicdeflation.cryptogenerator.exchange.impl;

import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import lombok.Data;

@Data
public class SymbolNotFoundException extends Exception {

    private String baseAsset;
    private String quoteAsset;
    private IntervalType intervalType;
    private Exchange exchange;
    private Market market;

    public SymbolNotFoundException(String baseAsset, String quoteAsset, Exchange exchange, Market market, IntervalType intervalType) {
        this.baseAsset = baseAsset;
        this.quoteAsset = quoteAsset;
        this.intervalType = intervalType;
        this.exchange = exchange;
        this.market = market;
    }

    @Override
    public String toString() {
        return "SymbolNotFoundException {" +
                "baseAsset='" + baseAsset + '\'' +
                ", quoteAsset='" + quoteAsset + '\'' +
                ", intervalType=" + intervalType +
                ", exchange=" + exchange +
                ", market=" + market +
                '}';
    }

}
