package com.cosmicdeflation.cryptogenerator.mvel;

/**
 * Errore nella generazione del codice MVEL (es. Cursor Cloud Agent o timeout).
 */
public class MvelCodeGenerationException extends RuntimeException {

    public MvelCodeGenerationException(String message) {
        super(message);
    }

    public MvelCodeGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
