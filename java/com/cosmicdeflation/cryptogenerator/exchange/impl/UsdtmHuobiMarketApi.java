package com.cosmicdeflation.cryptogenerator.exchange.impl;

import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.exchange.MarketApi;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Log4j2
@Service
public class UsdtmHuobiMarketApi implements MarketApi {

    @Override
    public Integer getCandleStickLimit() {
        return 1999;
    }


    @Override
    public Market getMarket() {
        return Market.USDT_M;
    }


    @Override
    public Exchange getType() {
        return Exchange.HUOBI;
    }
}
