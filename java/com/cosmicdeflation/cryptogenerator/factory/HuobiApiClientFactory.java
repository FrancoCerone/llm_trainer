package com.cosmicdeflation.cryptogenerator.factory;

import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.entity.ExchangeParam;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.exception.ExchangeParamNotFoundException;
import com.cosmicdeflation.cryptogenerator.repository.ExchangeParamRepository;
import com.cosmicdeflation.cryptogenerator.service.AuthenticationService;
import com.huobi.api.service.account.AccountAPIService;
import com.huobi.api.service.account.AccountAPIServiceImpl;
import com.huobi.api.service.market.MarketAPIService;
import com.huobi.api.service.market.MarketAPIServiceImpl;
import com.huobi.api.service.trade.TradeAPIService;
import com.huobi.api.service.trade.TradeAPIServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class HuobiApiClientFactory {

    @Autowired
    ExchangeParamRepository exchangeParamRepository;

    @Autowired
    AuthenticationService authenticationService;


    @Value("${huobi.api.baseUrl}")
    private String huobiUsdtmApiBseUrl;

    @Value("${huobi.api.usdtm.port}")
    private int huobiUsdtmPort;

    @Value("${huobi.api.market.port}")
    private int huobiMarketPort;

    // client to have candlesticks
    public MarketAPIService newMarketRestClient() {
        return new MarketAPIServiceImpl(huobiUsdtmApiBseUrl, huobiMarketPort);
    }


    public TradeAPIService newMarginRestClient() {
        User authenticatedUser = authenticationService.getAuthenticatedUser();
        ExchangeParam apiKey = exchangeParamRepository.findByUserAndExchangeAndKey(authenticatedUser, Exchange.HUOBI, "apiKey")
                .orElseThrow(() -> new ExchangeParamNotFoundException("apiKey", authenticatedUser.getId()));

        ExchangeParam secret = exchangeParamRepository.findByUserAndExchangeAndKey(authenticatedUser, Exchange.HUOBI, "secret")
                .orElseThrow(() -> new ExchangeParamNotFoundException("secret", authenticatedUser.getId()));
        return new TradeAPIServiceImpl(huobiUsdtmApiBseUrl, huobiUsdtmPort, apiKey.getValue(), secret.getValue());
    }

    public AccountAPIService newAccountRestApi() {
        User authenticatedUser = authenticationService.getAuthenticatedUser();
        ExchangeParam apiKey = exchangeParamRepository.findByUserAndExchangeAndKey(authenticatedUser, Exchange.HUOBI, "apiKey")
                .orElseThrow(() -> new ExchangeParamNotFoundException("apiKey", authenticatedUser.getId()));

        ExchangeParam secret = exchangeParamRepository.findByUserAndExchangeAndKey(authenticatedUser, Exchange.HUOBI, "secret")
                .orElseThrow(() -> new ExchangeParamNotFoundException("secret", authenticatedUser.getId()));
        return new AccountAPIServiceImpl(huobiUsdtmApiBseUrl, huobiUsdtmPort, apiKey.getValue(), secret.getValue());
    }
}
