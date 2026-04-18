package com.cosmicdeflation.cryptogenerator.factory;

import com.binance.api.client.BinanceApiRestClient;
import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.entity.ExchangeParam;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.exception.ExchangeParamNotFoundException;
import com.cosmicdeflation.cryptogenerator.repository.ExchangeParamRepository;
import com.cosmicdeflation.cryptogenerator.service.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @TODO move this class in the exchange package and make it not public but package private
 * because this class is used only by the BinanceSpotApi class
 * and we don't want to expose it to the rest of the application
 */
@Component
public class BinanceApiClientFactory {

    @Autowired
    ExchangeParamRepository exchangeParamRepository;

    @Autowired
    AuthenticationService authenticationService;


    @Value("${binance.api.spot.baseUrl}")
    private String spotApiBseUrl;

    @Value("${binance.api.spot.port}")
    private int spotApiPort;

    @Value("${binance.api.stream.baseUrl}")
    private String streamApiBseUrl;

    @Value("${binance.api.stream.port}")
    private int streamApiPort;


    public BinanceApiRestClient newAuthenticatedRestClient() {
        User authenticatedUser = authenticationService.getAuthenticatedUser();
        ExchangeParam apiKey = exchangeParamRepository.findByUserAndExchangeAndKey(authenticatedUser, Exchange.BINANCE, "apiKey")
                .orElseThrow(() -> new ExchangeParamNotFoundException("apiKey", authenticatedUser.getId()));

        ExchangeParam secret = exchangeParamRepository.findByUserAndExchangeAndKey(authenticatedUser, Exchange.BINANCE, "secret")
                .orElseThrow(() -> new ExchangeParamNotFoundException("secret", authenticatedUser.getId()));

        com.binance.api.client.BinanceApiClientFactory factory = com.binance.api.client.BinanceApiClientFactory.newInstance(apiKey.getValue(), secret.getValue(), spotApiBseUrl, spotApiPort, streamApiBseUrl, streamApiPort);
        return factory.newRestClient();
    }

    public BinanceApiRestClient newRestClient() {
        com.binance.api.client.BinanceApiClientFactory factory = com.binance.api.client.BinanceApiClientFactory.newInstance(spotApiBseUrl, spotApiPort, streamApiBseUrl, streamApiPort);
        return factory.newRestClient();
    }
}
