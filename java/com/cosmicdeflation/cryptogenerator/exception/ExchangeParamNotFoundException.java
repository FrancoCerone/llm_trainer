package com.cosmicdeflation.cryptogenerator.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class ExchangeParamNotFoundException extends RuntimeException {
    public ExchangeParamNotFoundException(String key, Integer userId) {
        super(String.format("Exchange Param with key=%s not found for the given User id=%d ", key, userId));
    }
}
