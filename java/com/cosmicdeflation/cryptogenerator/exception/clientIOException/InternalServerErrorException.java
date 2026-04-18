package com.cosmicdeflation.cryptogenerator.exception.clientIOException;

import org.springframework.web.client.RestClientException;

public class InternalServerErrorException extends RestClientException {
    public InternalServerErrorException(String message) {
        super(message);
    }
}
