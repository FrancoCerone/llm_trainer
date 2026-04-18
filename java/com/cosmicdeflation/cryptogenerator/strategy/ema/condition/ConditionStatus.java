package com.cosmicdeflation.cryptogenerator.strategy.ema.condition;

public enum ConditionStatus {
    /**
     * La condizione è disabilitata (parametri null/empty),
     * quindi NON blocca l'apertura di una posizione.
     */
    DISABLED,

    /**
     * La condizione è abilitata ed è soddisfatta,
     * quindi NON blocca l'apertura di una posizione.
     */
    MET,

    /**
     * La condizione è abilitata ma NON è soddisfatta,
     * quindi BLOCCA l'apertura di una posizione.
     */
    NOT_MET
}
