package com.cosmicdeflation.cryptogenerator.exchange;

import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.ExchangeMarketKeyDto;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.exchange.impl.SimulatedMarketApi;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class MarketApiProvider {

  private Map<ExchangeMarketKeyDto, MarketApi> exchangeMarketApiMap;

  public MarketApiProvider(List<MarketApi> marketApiList) {
    this.exchangeMarketApiMap = marketApiList.stream()
            .collect(Collectors.toMap(api -> new ExchangeMarketKeyDto(api.getType(), api.getMarket()), Function.identity()));
  }

  public MarketApi getMarketApi(Exchange exchange, Market market) {
    return getMarketApi(exchange, market, false);
  }

  public MarketApi getMarketApi(Exchange exchange, Market market, boolean isSimulation) {
    ExchangeMarketKeyDto key = ExchangeMarketKeyDto.builder().exchange(exchange).market(market).build();
    if (!exchangeMarketApiMap.containsKey(key)) {
      String message = String.format("Invalid request, exchange-market: %s-%s do not implemented!, possible values: %s",
              exchange.name(), market.name(), exchangeMarketApiMap.keySet());
      throw new IllegalArgumentException(message);
    }

    MarketApi marketApi = exchangeMarketApiMap.get(key);

    if (isSimulation) {
      return new SimulatedMarketApi(marketApi);
    }

    return marketApi;
  }
}
