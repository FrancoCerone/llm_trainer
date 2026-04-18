package com.cosmicdeflation.cryptogenerator.keycloak.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KeycloakCreateUserRequest {
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    @Builder.Default
    private Boolean enabled = true;
    @Builder.Default
    private Boolean emailVerified = false;
    private List<KeycloakCredential> credentials;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class KeycloakCredential {
        @Builder.Default
        private String type = "password";
        private String value;
        @Builder.Default
        private Boolean temporary = false;
    }
}
