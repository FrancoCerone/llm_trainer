package com.cosmicdeflation.cryptogenerator.exception.clientIOException;

import org.springframework.web.client.RestClientException;

public class NotFoundException extends RestClientException {

    public NotFoundException(String message) {
        super(message);
    }

}
