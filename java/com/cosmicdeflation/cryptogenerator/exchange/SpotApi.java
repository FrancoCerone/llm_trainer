package com.cosmicdeflation.cryptogenerator.exchange;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.OrderDto;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.exchange.impl.ExchangeApiException;
import org.springframework.stereotype.Component;

@Component
public interface SpotApi extends ExchangeApi {

    OrderDto newOrder(CreateNewOrder request);

    OrderDto getOrder(String baseAsset, String quoteAsset, Long orderId) throws ExchangeApiException;

    OrderDto cancelOrder(String baseAsset, String quoteAsset, Long orderId);

    Decimal getSpotTradingFee(String baseAsset, String quoteAsset);
}
