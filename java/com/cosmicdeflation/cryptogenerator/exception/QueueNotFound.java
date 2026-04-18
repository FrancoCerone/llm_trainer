package com.cosmicdeflation.cryptogenerator.exception;

import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
public class QueueNotFound extends RuntimeException {
    public QueueNotFound(IntervalType intervalType) {
        super(String.format("Queue not found for interval type %s", intervalType.name()));
    }
}
