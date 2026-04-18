package com.cosmicdeflation.cryptogenerator.mvel;

/**
 * Errore durante compilazione o esecuzione di espressioni MVEL.
 */
public class MVELExecutionException extends RuntimeException {

    public MVELExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
