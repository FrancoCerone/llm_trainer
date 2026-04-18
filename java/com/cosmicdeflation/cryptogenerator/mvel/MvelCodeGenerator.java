package com.cosmicdeflation.cryptogenerator.mvel;

/**
 * Genera il sorgente MVEL da un prompt utente (implementazione mock, Cursor Cloud Agent, ecc.).
 */
@FunctionalInterface
public interface MvelCodeGenerator {

    /**
     * @param prompt prompt in linguaggio naturale (mai null dal chiamante previsto)
     * @return sorgente MVEL da eseguire nell'iterazione
     */
    String generate(String prompt);
}
