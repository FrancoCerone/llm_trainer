package com.cosmicdeflation.cryptogenerator.exception;

import com.cosmicdeflation.cryptogenerator.utils.DateUtils;

import java.util.Date;

public class IterationException extends Exception {

    private static final String PREFIX_MESSAGE = "Iteration failed at ";

    public IterationException(Date iterationTime, String message, Throwable cause) {
        super(PREFIX_MESSAGE + DateUtils.convertDateToString(iterationTime) + " - " + message, cause);
    }

    public IterationException(Date iterationTime, String message) {
        super(PREFIX_MESSAGE + DateUtils.convertDateToString(iterationTime) + " - " + message);
    }

}
