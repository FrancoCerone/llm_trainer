package com.cosmicdeflation.cryptogenerator.configuration;

import com.cosmicdeflation.cryptogenerator.keycloak.config.KeycloakProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

@Configuration
@RequiredArgsConstructor
public class JwtConfiguration {

    private final KeycloakProperties keycloakProperties;

    @Bean
    public JwtDecoder jwtDecoder() {
        // Configure JWT decoder to validate tokens using Keycloak's JWKS endpoint
        return NimbusJwtDecoder
                .withJwkSetUri(keycloakProperties.getJwkSetUrl())
                .build();
    }
}
