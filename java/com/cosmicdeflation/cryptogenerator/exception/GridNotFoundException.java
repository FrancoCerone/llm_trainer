package com.cosmicdeflation.cryptogenerator.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class GridNotFoundException extends RuntimeException {

    public GridNotFoundException(Double price) {
        super(String.format("Grid not found for price %s", price));
    }

    public GridNotFoundException(String message) {
        super(String.format("Grid not found: %s", message));
    }
}