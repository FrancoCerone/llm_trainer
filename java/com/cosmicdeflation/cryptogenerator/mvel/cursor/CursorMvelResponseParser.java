package com.cosmicdeflation.cryptogenerator.mvel.cursor;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Estrae il sorgente MVEL dal testo dell'assistente (fence markdown o testo intero).
 */
public final class CursorMvelResponseParser {

    private static final Pattern FENCED_BLOCK = Pattern.compile("```(?:mvel)?\\s*\\r?\\n(.*?)```", Pattern.DOTALL);

    private CursorMvelResponseParser() {
    }

    public static String extractMvelFromMessages(List<CursorCloudAgentClient.Message> messages) {
        for (int i = messages.size() - 1; i >= 0; i--) {
            CursorCloudAgentClient.Message m = messages.get(i);
            if (!"assistant_message".equalsIgnoreCase(m.type())) {
                continue;
            }
            String text = m.text();
            if (text == null || text.isBlank()) {
                continue;
            }
            String fromFence = lastFencedBlock(text);
            if (fromFence != null && !fromFence.isBlank()) {
                return fromFence.trim();
            }
            return text.trim();
        }
        throw new IllegalArgumentException("No assistant_message with MVEL content in Cursor conversation");
    }

    static String lastFencedBlock(String text) {
        String last = null;
        Matcher m = FENCED_BLOCK.matcher(text);
        while (m.find()) {
            last = m.group(1);
        }
        return last;
    }
}
