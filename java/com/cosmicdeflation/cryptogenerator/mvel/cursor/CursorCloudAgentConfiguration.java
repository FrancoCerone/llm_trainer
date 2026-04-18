package com.cosmicdeflation.cryptogenerator.mvel.cursor;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
@EnableConfigurationProperties(CursorCloudAgentProperties.class)
public class CursorCloudAgentConfiguration {

    @Bean
    @Qualifier("cursorCloudAgentRestTemplate")
    RestTemplate cursorCloudAgentRestTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(30))
                .setReadTimeout(Duration.ofMinutes(2))
                .build();
    }

    @Bean
    CursorCloudAgentClient cursorCloudAgentClient(
            @Qualifier("cursorCloudAgentRestTemplate") RestTemplate restTemplate,
            CursorCloudAgentProperties properties) {
        return new CursorCloudAgentClient(restTemplate, properties);
    }
}
