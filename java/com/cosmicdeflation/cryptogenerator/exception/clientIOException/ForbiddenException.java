package com.cosmicdeflation.cryptogenerator.exception.clientIOException;

import org.springframework.web.client.RestClientException;

public class ForbiddenException extends RestClientException {
    public ForbiddenException(String message) {
        super(message);
    }
}
