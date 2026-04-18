package com.cosmicdeflation.cryptogenerator.exchange;

import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.exception.BadRequestException;
import com.cosmicdeflation.cryptogenerator.exchange.impl.SimulatedSpotApi;
import com.cosmicdeflation.cryptogenerator.repository.OrderRepository;
import com.cosmicdeflation.cryptogenerator.service.CandleStickService;
import com.cosmicdeflation.cryptogenerator.service.IterationService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class SpotApiProvider {

    private Map<Exchange, SpotApi> exchangeSpotApiMap;
    private OrderRepository orderRepository;
    private CandleStickService candleStickService;
    private IterationService iterationService;


    public SpotApiProvider(
            List<SpotApi> spotApiList,
            OrderRepository orderRepository,
            IterationService iterationService,
            CandleStickService candleStickService
    ) {
        this.exchangeSpotApiMap = spotApiList.stream()
                .collect(Collectors.toMap(SpotApi::getType, Function.identity()));

        this.orderRepository = orderRepository;
        this.iterationService = iterationService;
        this.candleStickService = candleStickService;
    }


    public SpotApi getSpotApi(Exchange exchange, boolean isSimulation) {

        if (!exchangeSpotApiMap.containsKey(exchange)) {
            String message = String.format("Invalid exchange %s ", exchange.name());
            throw new BadRequestException(message);
        }

        SpotApi spotApi = exchangeSpotApiMap.get(exchange);

        if (isSimulation) {
            return new SimulatedSpotApi(spotApi, orderRepository, candleStickService, iterationService);
        }

        return spotApi;
    }
}
