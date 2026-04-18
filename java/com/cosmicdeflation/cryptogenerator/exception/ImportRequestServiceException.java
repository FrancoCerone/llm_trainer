package com.cosmicdeflation.cryptogenerator.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class ImportRequestServiceException extends Exception {
    public ImportRequestServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
