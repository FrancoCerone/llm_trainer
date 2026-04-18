package com.cosmicdeflation.cryptogenerator.mvel;

import java.util.Locale;

/**
 * Mock locale: non chiama API esterne; produce script MVEL deterministici per test/sviluppo.
 */
public final class MockMvelCodeGenerator implements MvelCodeGenerator {

    /**
     * Chiave usata dallo script mock del contatore (persistita in {@code params}).
     */
    public static final String MOCK_COUNTER_PARAM = "llmMockCounter";

    @Override
    public String generate(String prompt) {
        String normalized = prompt.toLowerCase(Locale.ROOT);
        if (normalized.contains("contatore")
                || normalized.contains("counter")
                || normalized.contains("increment")) {
            return mockCounterStoppingAtTen();
        }
        return "iteration";
    }

    private static String mockCounterStoppingAtTen() {
        String key = MOCK_COUNTER_PARAM;
        return ""
                + "def c = params.get(\"" + key + "\");\n"
                + "if (c == null) { c = 0; }\n"
                + "c = c + 1;\n"
                + "params.put(\"" + key + "\", c);\n"
                + "if (c >= 10) {\n"
                + "  iteration.getTradingStrategy().setStatus(\n"
                + "    com.cosmicdeflation.cryptogenerator.entity.TradingStrategy.Status.COMPLETED);\n"
                + "}\n"
                + "iteration";
    }
}
