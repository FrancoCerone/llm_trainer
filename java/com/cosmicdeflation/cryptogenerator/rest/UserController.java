package com.cosmicdeflation.cryptogenerator.rest;

import com.cosmicdeflation.cryptogenerator.dto.CreateExchangeUserParamRequest;
import com.cosmicdeflation.cryptogenerator.dto.CreateUserRequest;
import com.cosmicdeflation.cryptogenerator.dto.ExchangeParamDto;
import com.cosmicdeflation.cryptogenerator.dto.UserDto;
import com.cosmicdeflation.cryptogenerator.service.ExchangeCredentialService;
import com.cosmicdeflation.cryptogenerator.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Transactional
@Slf4j
public class UserController {

    private final UserService userService;
    private final ExchangeCredentialService exchangeCredentialService;

    @PostMapping()
    public UserDto createUser(@RequestBody CreateUserRequest request) {
        log.info("Creating user: {}", request.getUsername());
        return userService.createUser(request);
    }

    @GetMapping()
    public UserDto getCurrentUserInfo(@AuthenticationPrincipal Jwt jwt) {
        log.info("Getting current user info from JWT token");

        String username = jwt.getClaimAsString("preferred_username");
        if (username == null) {
            username = jwt.getClaimAsString("sub"); // fallback to subject claim
        }

        if (username == null) {
            throw new RuntimeException("Could not extract username from JWT token");
        }

        log.info("Extracted username from JWT: {}", username);

        return userService.getCurrentUser(username);
    }

    @GetMapping(value="/{id}")
    public UserDto getUser(@PathVariable Integer id) {
        return userService.getUser(id);
    }

    @PostMapping(value="/{id}/exchange-param")
    public ExchangeParamDto addExchangeUserParam(@PathVariable Integer id, @RequestBody CreateExchangeUserParamRequest request) {
        return exchangeCredentialService.createExchangeUserParam(id, request);
    }
}
