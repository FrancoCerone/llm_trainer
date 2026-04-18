package com.cosmicdeflation.cryptogenerator.keycloak.client;

import com.cosmicdeflation.cryptogenerator.dto.auth.LoginResponse;
import com.cosmicdeflation.cryptogenerator.dto.auth.UserInfoResponse;
import com.cosmicdeflation.cryptogenerator.keycloak.dto.KeycloakCreateUserRequest;
import com.cosmicdeflation.cryptogenerator.keycloak.dto.KeycloakUserRepresentation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@FeignClient(
    name = "keycloak-client",
    url = "${keycloak.server-url}",
    configuration = KeycloakFeignConfig.class
)
public interface KeycloakClient {

    // Token endpoint for Direct Grant (login)
    @PostMapping(value = "/realms/{realm}/protocol/openid-connect/token",
                consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    LoginResponse getToken(@PathVariable String realm, @RequestBody Map<String, ?> formParams);

    // UserInfo endpoint
    @GetMapping("/realms/{realm}/protocol/openid-connect/userinfo")
    UserInfoResponse getUserInfo(@PathVariable String realm,
                                @RequestHeader("Authorization") String authorization);

    // Logout endpoint
    @PostMapping(value = "/realms/{realm}/protocol/openid-connect/logout",
                consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    void logout(@PathVariable String realm, @RequestBody Map<String, ?> formParams);

    // Admin API - Get Admin Token
    @PostMapping(value = "/realms/master/protocol/openid-connect/token",
                consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    LoginResponse getAdminToken(@RequestBody Map<String, ?> formParams);

    // Admin API - Create User
    @PostMapping("/admin/realms/{realm}/users")
    void createUser(@PathVariable String realm,
                   @RequestHeader("Authorization") String authorization,
                   @RequestBody KeycloakCreateUserRequest user);

    // Admin API - Get Users
    @GetMapping("/admin/realms/{realm}/users")
    List<KeycloakUserRepresentation> getUsers(@PathVariable String realm,
                                             @RequestHeader("Authorization") String authorization,
                                             @RequestParam(required = false) String username);

    // Admin API - Logout all sessions for user
    @PostMapping("/admin/realms/{realm}/users/{userId}/logout")
    void logoutAllSessions(@PathVariable String realm,
                          @PathVariable String userId,
                          @RequestHeader("Authorization") String authorization);
}
