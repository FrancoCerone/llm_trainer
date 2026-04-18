package com.cosmicdeflation.cryptogenerator.exchange.impl;

import com.binance.api.client.BinanceApiRestClient;
import com.binance.api.client.domain.account.NewOrder;
import com.binance.api.client.domain.account.NewOrderResponse;
import com.binance.api.client.domain.account.Order;
import com.binance.api.client.domain.account.Trade;
import com.binance.api.client.domain.account.request.CancelOrderRequest;
import com.binance.api.client.domain.account.request.OrderStatusRequest;
import com.binance.api.client.exception.BinanceApiException;
import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.dto.OrderDto;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.exchange.SpotApi;
import com.cosmicdeflation.cryptogenerator.factory.BinanceApiClientFactory;
import com.cosmicdeflation.cryptogenerator.factory.BinanceOrderRequestFactory;
import com.cosmicdeflation.cryptogenerator.factory.OrderFactory;
import com.cosmicdeflation.cryptogenerator.service.AuthenticationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class BinanceSpotApi implements SpotApi {

    private final AuthenticationService authenticationService;

    private final BinanceApiClientFactory binanceApiClientFactory;

    private final BinanceQuantityService binanceQuantityService;


    @Override
    public OrderDto newOrder(CreateNewOrder request) {
        BinanceApiRestClient binanceApiRestClient = binanceApiClientFactory.newAuthenticatedRestClient();
        Decimal originalQuantity = request.getQuantity();
        Decimal normalizedQuantity = binanceQuantityService.normalizeQuantity(
                request.getBaseAsset(),
                request.getQuoteAsset(),
                request.getExchange().name(),
                request.getMarket().name(),
                originalQuantity
        );
        request.setQuantity(normalizedQuantity);
        NewOrder newOrder = BinanceOrderRequestFactory.createBinanceOrder(request);
        NewOrderResponse newOrderResponse;
        try {
            newOrderResponse = binanceApiRestClient.newOrder(newOrder);
        } catch (BinanceApiException e) {
            //@todo dobbiamo creare un oggetto che converta le BinanceApiException in eccezioni interne
            throw e;
        }
        return OrderFactory.create(request, newOrderResponse, authenticationService.getAuthenticatedUser());
    }

    @Override
    public OrderDto getOrder(String baseAsset, String quoteAsset, Long exchangeOrderId) {
        String symbol = baseAsset + quoteAsset;
        BinanceApiRestClient binanceApiRestClient = binanceApiClientFactory.newAuthenticatedRestClient();
        OrderStatusRequest orderStatusRequest = new OrderStatusRequest(symbol, exchangeOrderId);
        Order orderStatusResponse;
        List<Trade> trades;
        try {
            orderStatusResponse = binanceApiRestClient.getOrderStatus(orderStatusRequest);
            trades = binanceApiRestClient.getMyTradesByOrderId(symbol, exchangeOrderId);

        } catch (BinanceApiException e) {
            //@todo dobbiamo creare un oggetto che converta le BinanceApiException in eccezioni interne
            throw e;
        }

        return OrderFactory.create(
                Exchange.BINANCE,
                Market.SPOT,
                baseAsset,
                quoteAsset,
                orderStatusResponse,
                trades,
                authenticationService.getAuthenticatedUser()
        );
    }

    @Override
    public OrderDto  cancelOrder(String baseAsset, String quoteAsset, Long exchangeOrderId) {
        BinanceApiRestClient binanceApiRestClient = binanceApiClientFactory.newAuthenticatedRestClient();

        String symbol = baseAsset + quoteAsset;
        CancelOrderRequest cancelOrderRequest = new CancelOrderRequest(symbol, exchangeOrderId);
        try {
            binanceApiRestClient.cancelOrder(cancelOrderRequest);
        } catch (BinanceApiException e) {
            //@todo dobbiamo creare un oggetto che converta le BinanceApiException in eccezioni interne

            //when you cancel the order twice, the second time you get
            //{"code": -2011, "msg": "Unknown order sent."}
            //we consider the api idempotent
            if (e.getError().getCode() != -2011) {
                throw e;
            }
        }

        return getOrder(baseAsset, quoteAsset, exchangeOrderId);
    }

    @Override
    public Decimal getSpotTradingFee(String baseAsset, String quoteAsset) {
        //TODO nella libreria del binance api client nonc'è il metodo per
        //chiamare l'api /sapi/v1/asset/tradeFee
        //valutare se implementarla
        return Decimal.valueOf(0.001);
    }

    @Override
    public Exchange getType() {
        return Exchange.BINANCE;
    }
}
