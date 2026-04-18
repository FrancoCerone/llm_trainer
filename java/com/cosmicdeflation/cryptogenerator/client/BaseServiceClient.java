package com.cosmicdeflation.cryptogenerator.client;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.error.ProvidedResponseErrorHandler;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

public abstract class BaseServiceClient<T> {

    protected abstract String getUsername();

    protected abstract String getPassword();

    protected abstract String getSchema();

    protected abstract Integer getPort();

    protected abstract String getHost();


    protected RestTemplate createRestTemplateWithBasicAuth() {
        RestTemplate restTemplate = new RestTemplate();


        restTemplate.setErrorHandler(new ProvidedResponseErrorHandler());
        HttpHeaders headers = new HttpHeaders();
        String auth = getUsername() + ":" + getPassword();
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.ISO_8859_1));
        String authHeader = "Basic " + new String(encodedAuth);
        headers.set("Authorization", authHeader);
        return restTemplate;
    }

    protected String getUri() {
        try {
            // Costruisci l'URI utilizzando schema, host e porta
            String rawUri = String.format("%s://%s:%s", getSchema(), getHost(), getPort());

            URI uri = new URI(rawUri);

            // Ritorna schema://host se la porta è predefinita, altrimenti aggiungi la porta
            return uri.getPort() == -1 ? uri.getScheme() + "://" + uri.getHost() : uri.toString();
        } catch (Exception e) {
            throw new IllegalArgumentException("Error constructing URI", e);
        }
    }

    protected String createAuthHeader() {
        String auth = getUsername() + ":" + getPassword();
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.ISO_8859_1));
        return "Basic " + new String(encodedAuth);
    }

    public T callExternalService(String url) throws RestClientException {
        return callExternalService(url, HttpMethod.GET);
    }

    public T callExternalService(String url, HttpMethod httpMethod) throws RestClientException {
        try {
            HttpHeaders headers = createHeaders();
            HttpEntity<String> httpEntity = createHttpEntity(headers);
            RestTemplate restTemplate = createRestTemplateWithBasicAuth();
            ParameterizedTypeReference<T> responseType = createParameterizedTypeReference();
            ResponseEntity<T> response = restTemplate.exchange(url, httpMethod, httpEntity, responseType);

            return response.getBody();
        } catch (Exception e) {
            throw new RestClientException(e.getMessage(), e);
        }
    }

    protected static HttpEntity<String> createHttpEntity(HttpHeaders headers) {
        return new HttpEntity<>(headers);
    }

    protected HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", createAuthHeader());
        return headers;
    }

    protected org.springframework.core.ParameterizedTypeReference<T> createParameterizedTypeReference() {
        return new ParameterizedTypeReference<T>() {
        };
    }

    protected String encodeURIComponent(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("Error encoding URL parameter", e);
        }
    }

    protected String encodeStringDate(String value) {
        value = value.replace("+0000", "UTC");
        return value;
    }

    protected Long getLongValueByKey(Map<String, Object> item, String key) {
        Object value = item.get(key);
        if (value == null) {
            return null;
        } else if (value instanceof Integer) {
            return Long.valueOf((Integer) value);
        } else if (value instanceof Long) {
            return (Long) value;
        } else {
            throw new IllegalArgumentException("Value for key '" + key + "' is not a valid Integer or Long:" + value);
        }
    }


    protected static Decimal getDecimalValueByKey(Map<String, Object> item, String key) {
        if (item.get(key) != null) {
            return new Decimal((Double) item.get(key));
        } else {
            return null;
        }
    }

}
