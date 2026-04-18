package com.cosmicdeflation.cryptogenerator.error;

import com.cosmicdeflation.cryptogenerator.dto.ClientHelper.ClientHelper;
import com.cosmicdeflation.cryptogenerator.exception.clientIOException.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.io.IOUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.ResponseErrorHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Log4j2
public class ProvidedResponseErrorHandler implements ResponseErrorHandler {

    @Override
    public boolean hasError(ClientHttpResponse response) throws IOException {
        return ClientHelper.isError(HttpStatus.valueOf(response.getStatusCode().value()));
    }

    @Override
    public void handleError(ClientHttpResponse response) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        int statusCode = response.getStatusCode().value();
        String message;
        try {
            String body = IOUtils.toString(response.getBody(), StandardCharsets.UTF_8);
            if (body != null && !body.isBlank()) {
                JsonNode rootNode = mapper.readTree(body);
                message = rootNode.has("message")
                        ? rootNode.get("message").asText()
                        : response.getStatusText();
            } else {
                message = response.getStatusText();
            }
        } catch (Exception e) {
            log.error("Error parsing error body: {}", e.getMessage(), e);
            message = response.getStatusText() + " " + e.getMessage();
        }


        switch (statusCode) {
            case 400:
                throw new BadRequestException(message);
            case 401:
                throw new UnauthorizedException(message);
            case 403:
                throw new ForbiddenException(message);
            case 404:
                throw new NotFoundException(message);
            case 500:
                throw new InternalServerErrorException(message);
            default:
                throw new CloudException(statusCode, message);
        }
    }


}
