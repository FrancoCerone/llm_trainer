package com.cosmicdeflation.cryptogenerator.strategy.ema.condition;

import java.util.Optional;
import java.util.function.Supplier;

public abstract class AbstractConditionService {

    /**
     * Verifica rapidamente se il parametro (che abilita la condizione)
     * è disabilitato (null o empty).
     */
    protected <T> boolean isConditionDisabled(Optional<T> param) {
        return param.isEmpty();
    }

    /**
     * Metodo template che gestisce la logica comune:
     * - Se il parametro associato alla condizione è assente (Optional.empty()),
     * la condizione è considerata disabilitata => DISABLED.
     * - Se il parametro è presente, invochiamo la lambda "isConditionNotMet":
     * > Se la lambda ritorna true => condizione soddisfatta => MET.
     * > Altrimenti => condizione non soddisfatta => NOT_MET.
     *
     * @param param             L'Optional che indica se la condizione è abilitata (presente) o disabilitata (vuota).
     * @param isConditionNotMet Lambda/funzione che restituisce true se la condizione è soddisfatta, false altrimenti.
     * @return ConditionStatus (DISABLED, MET o NOT_MET).
     */
    protected <T> ConditionStatus evaluateCondition(Optional<T> param, Supplier<Boolean> isConditionNotMet) {
        if (isConditionDisabled(param)) {
            return ConditionStatus.DISABLED;
        }
        boolean conditionNotMet = !isConditionNotMet.get();
        return conditionNotMet ? ConditionStatus.MET : ConditionStatus.NOT_MET;
    }
}
