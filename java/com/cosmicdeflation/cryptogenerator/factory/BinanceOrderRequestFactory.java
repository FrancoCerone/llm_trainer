package com.cosmicdeflation.cryptogenerator.factory;

import com.binance.api.client.domain.OrderSide;
import com.binance.api.client.domain.OrderType;
import com.binance.api.client.domain.TimeInForce;
import com.binance.api.client.domain.account.NewOrder;
import com.binance.api.client.domain.account.NewOrderResponseType;
import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.OrderTimeInForce;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;

public class BinanceOrderRequestFactory {

  private BinanceOrderRequestFactory() {
  }

  public static NewOrder createBinanceOrder(CreateNewOrder request) {

    String symbol = request.getBaseAsset() + request.getQuoteAsset();
    OrderSide orderSide = OrderSide.valueOf(request.getOrderSide().name());
    OrderType orderType = OrderType.valueOf(request.getType().name());
    Decimal price = request.getPrice();
    Decimal quantity = request.getQuantity();

    return createBinanceOrder(symbol, orderSide, orderType, quantity, price);
  }

  public static NewOrder createBinanceOrder(String symbol, OrderSide orderSide, OrderType orderType, Decimal quantity, Decimal price) {
    TimeInForce timeInForce = orderType == OrderType.LIMIT ? TimeInForce.GTC : null;
    NewOrder newOrder = new NewOrder(symbol, orderSide, orderType, timeInForce, quantity.toString());
    newOrder.newOrderRespType(NewOrderResponseType.FULL);
    if (orderType == OrderType.LIMIT) {
      newOrder.price(price.toString());
    }
    return newOrder;
  }

  public static NewOrder createLimitOrder(String symbol, OrderSide orderSide, OrderTimeInForce timeInForce, Double quantity, Double price) {
    return new NewOrder(symbol, orderSide, OrderType.LIMIT, TimeInForce.valueOf(timeInForce.name()), quantity.toString(), price.toString());
  }

  public static NewOrder createBuyLimitOrder(String symbol, OrderTimeInForce timeInForce, Decimal quantity, Decimal price) {
    return new NewOrder(symbol, OrderSide.BUY, OrderType.LIMIT, TimeInForce.valueOf(timeInForce.name()), quantity.toString(), price.toString());
  }

  public static NewOrder createBuyMarketOrder(String symbol, Decimal quantity) {
    return new NewOrder(symbol, OrderSide.BUY, OrderType.MARKET, null, quantity.toString());
  }

  public static NewOrder createSellMarketOrder(String symbol, Double quantity) {
    return new NewOrder(symbol, OrderSide.SELL, OrderType.MARKET, null, quantity.toString());
  }
}
