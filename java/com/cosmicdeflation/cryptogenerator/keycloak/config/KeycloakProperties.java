package com.cosmicdeflation.cryptogenerator.keycloak.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "keycloak")
@EnableConfigurationProperties
public class KeycloakProperties {

    private String serverUrl;
    private String realm;
    private String clientId;
    private String clientSecret;
    private Admin admin = new Admin();

    @Data
    public static class Admin {
        private String username = "admin";
        private String password = "admin";
        private String clientId = "admin-cli";
    }

    public String getTokenUrl() {
        return serverUrl + "/realms/" + realm + "/protocol/openid-connect/token";
    }

    public String getUserInfoUrl() {
        return serverUrl + "/realms/" + realm + "/protocol/openid-connect/userinfo";
    }

    public String getLogoutUrl() {
        return serverUrl + "/realms/" + realm + "/protocol/openid-connect/logout";
    }

    public String getAdminUsersUrl() {
        return serverUrl + "/admin/realms/" + realm + "/users";
    }

    public String getAdminTokenUrl() {
        return serverUrl + "/realms/master/protocol/openid-connect/token";
    }

    public String getJwkSetUrl() {
        return serverUrl + "/realms/" + realm + "/protocol/openid-connect/certs";
    }
}
