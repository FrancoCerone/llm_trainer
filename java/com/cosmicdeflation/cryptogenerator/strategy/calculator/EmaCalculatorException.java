package com.cosmicdeflation.cryptogenerator.strategy.calculator;

/**
 * Classe custom per gestire eccezioni specifiche nel calcolo della EMA.
 */
public class EmaCalculatorException extends Exception {

    /**
     * Costruttore per creare un'istanza della classe con un messaggio specifico.
     *
     * @param message Messaggio descrittivo dell'errore
     */
    public EmaCalculatorException(String message) {
        super(message);
    }
}
