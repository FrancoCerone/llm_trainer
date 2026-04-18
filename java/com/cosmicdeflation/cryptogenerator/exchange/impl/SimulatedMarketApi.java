package com.cosmicdeflation.cryptogenerator.exchange.impl;

import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.exchange.MarketApi;

public class SimulatedMarketApi implements MarketApi {

    private MarketApi marketApi;


    public SimulatedMarketApi(MarketApi marketApi) {
        this.marketApi = marketApi;
    }


    @Override
    public Integer getCandleStickLimit() {
        return marketApi.getCandleStickLimit();
    }

    @Override
    public Market getMarket() {
        return marketApi.getMarket();
    }

    @Override
    public Exchange getType() {
        return marketApi.getType();
    }
}
