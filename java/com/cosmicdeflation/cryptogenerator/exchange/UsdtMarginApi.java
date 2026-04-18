package com.cosmicdeflation.cryptogenerator.exchange;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.OrderDto;
import com.cosmicdeflation.cryptogenerator.dto.OrderType;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.dto.request.UpdateTPSLRequest;
import com.cosmicdeflation.cryptogenerator.exception.OrderException;
import com.cosmicdeflation.cryptogenerator.exchange.impl.ExchangeApiException;
import org.springframework.stereotype.Component;

@Component
public interface UsdtMarginApi extends ExchangeApi {

    OrderDto openPosition(CreateNewOrder request) throws ExchangeApiException;

    OrderDto closePosition(CreateNewOrder closeOrder) throws ExchangeApiException;

    OrderDto getPositionStatus(OrderDto order) throws ExchangeApiException;

    Decimal getTradingFeeRate(String baseAsset, String quoteAsset, OrderType orderType);


    OrderDto createTPSL(OrderDto order, UpdateTPSLRequest request) throws ExchangeApiException, OrderException;

    OrderDto cancelTPSL(OrderDto orderDto) throws ExchangeApiException;
}
