package com.cosmicdeflation.cryptogenerator.mvel.cursor;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Client HTTP per la <a href="https://cursor.com/docs/cloud-agent/api/endpoints">Cloud Agents API</a> di Cursor.
 */
public class CursorCloudAgentClient {

    private final RestTemplate restTemplate;
    private final CursorCloudAgentProperties properties;

    public CursorCloudAgentClient(RestTemplate restTemplate, CursorCloudAgentProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    public String launchAgent(String promptText) {
        validateRepositoryForLaunch();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("prompt", Map.of("text", promptText));
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("repository", properties.getSource().getRepository());
        source.put("ref", properties.getSource().getRef());
        body.put("source", source);
        body.put("target", Map.of("autoCreatePr", false));
        if (properties.getModel() != null && !properties.getModel().isBlank()) {
            body.put("model", properties.getModel());
        }

        HttpHeaders headers = jsonHeadersWithAuth();
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        try {
            ResponseEntity<AgentResponse> response = restTemplate.exchange(
                    trimSlash(properties.getBaseUrl()) + "/v0/agents",
                    HttpMethod.POST,
                    entity,
                    AgentResponse.class);
            AgentResponse ag = response.getBody();
            if (ag == null || ag.id() == null || ag.id().isBlank()) {
                throw new IllegalStateException("Cursor launch response missing agent id");
            }
            return ag.id();
        } catch (HttpStatusCodeException e) {
            throw new IllegalStateException(
                    "Cursor POST /v0/agents failed: HTTP " + e.getStatusCode() + " — " + e.getResponseBodyAsString(),
                    e);
        }
    }

    public String getAgentStatus(String agentId) {
        HttpHeaders headers = jsonHeadersWithAuth();
        try {
            ResponseEntity<AgentResponse> response = restTemplate.exchange(
                    trimSlash(properties.getBaseUrl()) + "/v0/agents/" + agentId,
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    AgentResponse.class);
            AgentResponse body = response.getBody();
            return body != null && body.status() != null ? body.status() : "";
        } catch (HttpStatusCodeException e) {
            throw new IllegalStateException(
                    "Cursor GET /v0/agents/" + agentId + " failed: HTTP "
                            + e.getStatusCode() + " — " + e.getResponseBodyAsString(),
                    e);
        }
    }

    public List<Message> getConversation(String agentId) {
        HttpHeaders headers = jsonHeadersWithAuth();
        try {
            ResponseEntity<ConversationResponse> response = restTemplate.exchange(
                    trimSlash(properties.getBaseUrl()) + "/v0/agents/" + agentId + "/conversation",
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    ConversationResponse.class);
            ConversationResponse body = response.getBody();
            if (body == null || body.messages() == null) {
                return List.of();
            }
            return body.messages();
        } catch (HttpStatusCodeException e) {
            throw new IllegalStateException(
                    "Cursor GET conversation failed: HTTP " + e.getStatusCode()
                            + " — " + e.getResponseBodyAsString(),
                    e);
        }
    }

    private HttpHeaders jsonHeadersWithAuth() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        String raw = properties.getApiKey() + ":";
        String encoded = Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
        headers.set("Authorization", "Basic " + encoded);
        return headers;
    }

    private static String trimSlash(String base) {
        if (base == null || base.isEmpty()) {
            return "";
        }
        return base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
    }

    /**
     * Cursor Cloud Agents accept only GitHub HTTPS repository URLs ({@code source.repository}).
     * Other hosts (e.g. GitLab) return HTTP 400 {@code invalid_argument}.
     *
     * @see <a href="https://cursor.com/docs/cloud-agent/api/endpoints">Launch an Agent</a>
     */
    private void validateRepositoryForLaunch() {
        String repo = properties.getSource() != null ? properties.getSource().getRepository() : null;
        if (repo == null || repo.isBlank()) {
            throw new IllegalStateException(
                    "cursor.cloud-agent.source.repository must be set to a GitHub repository URL");
        }
        String lower = repo.trim().toLowerCase(Locale.ROOT);
        if (!lower.startsWith("https://github.com/")) {
            throw new IllegalStateException(
                    "Cursor Cloud Agents API requires source.repository to be a GitHub URL "
                            + "(https://github.com/org/repo). Got: "
                            + repo
                            + ". GitLab or other hosts are not supported.");
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AgentResponse(String id, String name, String status) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ConversationResponse(String id, List<Message> messages) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Message(String id, String type, String text) {
    }
}
