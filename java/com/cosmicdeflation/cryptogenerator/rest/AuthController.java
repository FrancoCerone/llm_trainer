package com.cosmicdeflation.cryptogenerator.rest;

import com.cosmicdeflation.cryptogenerator.dto.auth.LoginRequest;
import com.cosmicdeflation.cryptogenerator.dto.auth.LoginResponse;
import com.cosmicdeflation.cryptogenerator.dto.auth.RefreshTokenRequest;
import com.cosmicdeflation.cryptogenerator.keycloak.service.KeycloakAuthenticationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AuthController {

    private final KeycloakAuthenticationService keycloakAuthService;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        log.info("Login request for user: {}", request.getUsername());
        return keycloakAuthService.login(request);
    }

    @PostMapping("/refresh")
    public LoginResponse refreshToken(@RequestBody RefreshTokenRequest request) {
        log.info("Token refresh request");
        return keycloakAuthService.refreshToken(request);
    }

    @PostMapping("/logout")
    public void logout(@RequestBody RefreshTokenRequest request) {
        log.info("Logout request");
        keycloakAuthService.logout(request.getRefreshToken());
    }

    @PostMapping("/admin-logout/{username}")
    public void adminLogout(@PathVariable String username) {
        log.info("Admin logout request for user: {}", username);
        keycloakAuthService.adminLogoutUser(username);
    }
}
