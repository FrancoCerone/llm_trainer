package com.cosmicdeflation.cryptogenerator.exchange;

import com.cosmicdeflation.cryptogenerator.dto.Market;
import org.springframework.stereotype.Component;

@Component
public interface MarketApi extends ExchangeApi {

    Integer getCandleStickLimit();


    Market getMarket();
}
