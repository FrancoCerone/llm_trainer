package com.cosmicdeflation.cryptogenerator.mvel;

import com.cosmicdeflation.cryptogenerator.mvel.cursor.CursorCloudAgentClient;
import com.cosmicdeflation.cryptogenerator.mvel.cursor.CursorCloudAgentProperties;
import com.cosmicdeflation.cryptogenerator.mvel.cursor.CursorMvelResponseParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

/**
 * Se {@link CursorCloudAgentProperties#isEnabled()} usa la Cloud Agents API di Cursor sul repo GitHub configurato;
 * altrimenti delega al {@link MockMvelCodeGenerator}.
 */
@Slf4j
@Component
public class ConfigurableMvelCodeGenerator implements MvelCodeGenerator {

    private final CursorCloudAgentProperties cursorProps;
    private final CursorCloudAgentClient cursorClient;
    private final MockMvelCodeGenerator mock = new MockMvelCodeGenerator();

    public ConfigurableMvelCodeGenerator(
            CursorCloudAgentProperties cursorProps,
            CursorCloudAgentClient cursorClient) {
        this.cursorProps = cursorProps;
        this.cursorClient = cursorClient;
    }

    @Override
    public String generate(String prompt) {
        if (!cursorProps.isEnabled()) {
            return mock.generate(prompt);
        }
        try {
            String taskText = buildAgentPrompt(prompt);
            String agentId = cursorClient.launchAgent(taskText);
            log.info(
                    "Cursor Cloud Agent launched id={} repository={} ref={}",
                    agentId,
                    cursorProps.getSource().getRepository(),
                    cursorProps.getSource().getRef());
            waitUntilFinished(agentId);
            List<CursorCloudAgentClient.Message> messages = cursorClient.getConversation(agentId);
            try {
                return CursorMvelResponseParser.extractMvelFromMessages(messages);
            } catch (IllegalArgumentException e) {
                throw new MvelCodeGenerationException(
                        "Could not extract MVEL from Cursor conversation for agent " + agentId,
                        e);
            }
        } catch (MvelCodeGenerationException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new MvelCodeGenerationException("Cursor Cloud Agent MVEL generation failed: " + e.getMessage(), e);
        }
    }

    private void waitUntilFinished(String agentId) {
        long deadline = System.currentTimeMillis() + cursorProps.getMaxWaitMs();
        while (System.currentTimeMillis() < deadline) {
            String status = normalizeStatus(cursorClient.getAgentStatus(agentId));
            if ("FINISHED".equals(status)) {
                return;
            }
            if ("ERROR".equals(status) || "EXPIRED".equals(status)) {
                throw new MvelCodeGenerationException(
                        "Cursor agent " + agentId + " ended with status " + status);
            }
            sleep(cursorProps.getPollIntervalMs());
        }
        throw new MvelCodeGenerationException("Timeout waiting for Cursor agent " + agentId);
    }

    private static String normalizeStatus(String raw) {
        return raw == null ? "" : raw.trim().toUpperCase(Locale.ROOT);
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new MvelCodeGenerationException("Interrupted while waiting for Cursor agent", e);
        }
    }

    private static String buildAgentPrompt(String userPrompt) {
        return "You are generating executable MVEL for the CryptoGenerator trading bot (strategy type LLM_BUILT).\n"
                + "Execution context:\n"
                + "- Variable `iteration`: com.cosmicdeflation.cryptogenerator.entity.StrategyIteration\n"
                + "- Variable `params`: java.util.Map<String, Object> (strategy parameters)\n"
                + "- The script MUST return the StrategyIteration instance (typically end with `iteration`).\n"
                + "- Inspect the repository for TradingStrategy, orders, and existing MVEL patterns.\n"
                + "\n"
                + "Output rules:\n"
                + "- Reply with ONLY the MVEL source inside one markdown fenced block: ```mvel ... ```\n"
                + "- No prose outside the fence.\n"
                + "\n"
                + "User request:\n"
                + userPrompt;
    }
}
