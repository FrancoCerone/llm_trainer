package com.cosmicdeflation.cryptogenerator.exchange;

import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.exception.BadRequestException;
import com.cosmicdeflation.cryptogenerator.exchange.impl.SimulatedUsdtMarginApi;
import com.cosmicdeflation.cryptogenerator.repository.OrderRepository;
import com.cosmicdeflation.cryptogenerator.service.CandleStickService;
import com.cosmicdeflation.cryptogenerator.service.IterationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class UsdtMarginApiProvider {

    private Map<Exchange, UsdtMarginApi> exchangeUsdtMarginApiMap;

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private IterationService iterationService;
    @Autowired
    private CandleStickService candleStickService;

    public UsdtMarginApiProvider(List<UsdtMarginApi> usdtMarginApiList) {
        this.exchangeUsdtMarginApiMap = usdtMarginApiList.stream()
                .collect(Collectors.toMap(UsdtMarginApi::getType, Function.identity()));
    }

    public UsdtMarginApi getUsdtMarginApi(Exchange exchange, boolean isSimulation) {

        if (!exchangeUsdtMarginApiMap.containsKey(exchange)) {
            String message = String.format("Invalid exchange %s ", exchange.name());
            throw new BadRequestException(message);
        }

        UsdtMarginApi usdtMarginApi = exchangeUsdtMarginApiMap.get(exchange);

        if (isSimulation) {
            return new SimulatedUsdtMarginApi(usdtMarginApi, orderRepository, iterationService, candleStickService);
        }

        return usdtMarginApi;
    }
}
