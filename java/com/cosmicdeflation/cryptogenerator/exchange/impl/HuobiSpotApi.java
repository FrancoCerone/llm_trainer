package com.cosmicdeflation.cryptogenerator.exchange.impl;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.OrderDto;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.exchange.SpotApi;
import org.springframework.stereotype.Service;

@Service
public class HuobiSpotApi implements SpotApi {

    public HuobiSpotApi() {

    }

    @Override
    public OrderDto newOrder(CreateNewOrder request) {
        return null;
    }

    @Override
    public OrderDto getOrder(String baseAsset, String quoteAsset, Long orderId) {
        return null;
    }

    @Override
    public OrderDto cancelOrder(String baseAsset, String quoteAsset, Long orderId) {
        return null;
    }

    @Override
    public Decimal getSpotTradingFee(String baseAsset, String quoteAsset) {
        //todo non sono riuscito a trovare maggiorni info
        //unico riferimento qua
        //https://coinmarketfees.com/exchange/huobi
        return Decimal.valueOf(0.002);
    }

    @Override
    public Exchange getType() {
        return null;
    }
}
