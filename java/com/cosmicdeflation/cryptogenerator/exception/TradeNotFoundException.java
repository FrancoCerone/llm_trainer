package com.cosmicdeflation.cryptogenerator.exception;

import com.cosmicdeflation.cryptogenerator.entity.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class TradeNotFoundException extends RuntimeException {

    public TradeNotFoundException() {
        super("Trade not found");
    }
    public TradeNotFoundException(Integer tradeId) {
        super(String.format("Trade id=%d not found", tradeId));
    }

    public TradeNotFoundException(Order openOrder) {
        super(String.format("Trade not found for order %s", openOrder.getId()));
    }
}