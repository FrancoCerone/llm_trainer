package com.cosmicdeflation.cryptogenerator.mvel;

import org.mvel2.MVEL;

import java.io.Serializable;
import java.util.Map;

/**
 * Esecuzione MVEL con contesto variabili (es. {@code iteration}, {@code params}).
 */
public final class MVELExecutorUtil {

    private MVELExecutorUtil() {
    }

    public static Object execute(String expression, Map<String, Object> context) {
        if (expression == null || expression.isBlank()) {
            throw new IllegalArgumentException("MVEL expression must not be null or blank");
        }
        if (context == null) {
            throw new IllegalArgumentException("MVEL context must not be null");
        }
        try {
            Serializable compiled = MVEL.compileExpression(expression);
            return MVEL.executeExpression(compiled, context);
        } catch (Exception e) {
            String detail = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            throw new MVELExecutionException("MVEL execution failed: " + detail, e);
        }
    }
}
