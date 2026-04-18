package com.cosmicdeflation.cryptogenerator.factory;

import static java.util.Objects.nonNull;

import com.cosmicdeflation.cryptogenerator.dto.TradeDto;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.Trade;

public class TradeFactory {

    private TradeFactory() {
    }

    public static TradeDto create(Trade trade) {
        Order openOrder = nonNull(trade.getOpenOrder()) ? trade.getOpenOrder() : null;
        Order closeOrder = nonNull(trade.getCloseOrder()) ? trade.getCloseOrder() : null;
        return TradeDto.builder()
                .id(trade.getId())
                .openOrder(openOrder != null ? OrderFactory.create(openOrder) : null)
                .closeOrder(closeOrder != null ? OrderFactory.create(closeOrder) : null)
                .rowDate(trade.getRowDate())
                .lastUpdate(trade.getLastUpdate())
                .build();
    }
}
