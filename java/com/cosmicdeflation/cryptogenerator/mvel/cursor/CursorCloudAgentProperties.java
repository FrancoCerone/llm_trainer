package com.cosmicdeflation.cryptogenerator.mvel.cursor;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cursor.cloud-agent")
public class CursorCloudAgentProperties {

    /**
     * Chiave API Cursor (dashboard). Preferire variabile {@code CURSOR_API_KEY}.
     */
    private String apiKey = "";

    private String baseUrl = "https://api.cursor.com";

    /** Modello esplicito oppure {@code default}. */
    private String model = "default";

    private Source source = new Source();

    private long pollIntervalMs = 10_000L;

    /** Attesa massima dell'agente prima di fallire (ms). */
    private long maxWaitMs = 30L * 60L * 1000L;

    public boolean isEnabled() {
        return apiKey != null && !apiKey.isBlank()
                && source != null
                && source.repository != null
                && !source.repository.isBlank();
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Source getSource() {
        return source;
    }

    public void setSource(Source source) {
        this.source = source;
    }

    public long getPollIntervalMs() {
        return pollIntervalMs;
    }

    public void setPollIntervalMs(long pollIntervalMs) {
        this.pollIntervalMs = pollIntervalMs;
    }

    public long getMaxWaitMs() {
        return maxWaitMs;
    }

    public void setMaxWaitMs(long maxWaitMs) {
        this.maxWaitMs = maxWaitMs;
    }

    public static class Source {

        /**
         * URL HTTPS del repository GitHub analizzato dall'agente (solo GitHub; es.
         * {@code https://github.com/org/cryptogenerator}). GitLab e altri host non sono supportati dall'API Cursor.
         */
        private String repository = "";

        private String ref = "main";

        public String getRepository() {
            return repository;
        }

        public void setRepository(String repository) {
            this.repository = repository;
        }

        public String getRef() {
            return ref;
        }

        public void setRef(String ref) {
            this.ref = ref;
        }
    }
}
