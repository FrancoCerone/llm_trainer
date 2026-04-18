package com.cosmicdeflation.cryptogenerator.exception.clientIOException;

import org.springframework.web.client.RestClientException;

public class UnauthorizedException extends RestClientException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
