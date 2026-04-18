package com.cosmicdeflation.cryptogenerator.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(Integer orderId) {
        super(String.format("Order id=%d not found", orderId));
    }

    public OrderNotFoundException(Long orderId) {
        super(String.format("Order id=%d not found", orderId));
    }
}