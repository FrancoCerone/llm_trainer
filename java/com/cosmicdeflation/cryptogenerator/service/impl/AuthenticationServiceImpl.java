package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.repository.UserRepository;
import com.cosmicdeflation.cryptogenerator.service.AuthenticationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AuthenticationServiceImpl implements AuthenticationService {

    @Autowired
    UserRepository userRepository;

    @Override
    public User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        log.debug("Authentication object: {}", authentication);
        log.debug("Authentication class: {}", authentication != null ? authentication.getClass().getName() : "null");

        if (authentication == null) {
            throw new AuthenticationCredentialsNotFoundException("No authentication object found in SecurityContextHolder");
        }

        if (authentication instanceof AnonymousAuthenticationToken) {
            throw new AuthenticationCredentialsNotFoundException("Anonymous authentication found - user not authenticated");
        }

        String username;
        Object principal = authentication.getPrincipal();

        log.debug("Principal object: {}", principal);
        log.debug("Principal class: {}", principal != null ? principal.getClass().getName() : "null");

        if (principal instanceof Jwt) {
            // Handle JWT token from Keycloak
            Jwt jwt = (Jwt) principal;
            log.debug("JWT claims: {}", jwt.getClaims());

            username = jwt.getClaimAsString("preferred_username");
            log.debug("Extracted preferred_username: {}", username);

            if (username == null) {
                username = jwt.getClaimAsString("sub"); // fallback to subject claim
                log.debug("Fallback to sub claim: {}", username);
            }
        } else if (principal instanceof UserDetails) {
            // Handle traditional UserDetails
            UserDetails userDetails = (UserDetails) principal;
            username = userDetails.getUsername();
            log.debug("Extracted username from UserDetails: {}", username);
        } else {
            log.error("Unsupported principal type: {}", principal.getClass());
            throw new AuthenticationCredentialsNotFoundException("Unsupported principal type: " + principal.getClass());
        }

        if (username == null) {
            log.error("Could not extract username from authentication principal");
            throw new AuthenticationCredentialsNotFoundException("Could not extract username from authentication principal");
        }

        log.debug("Looking up user with username: {}", username);
        final String finalUsername = username; // Make username effectively final for lambda
        return userRepository.findByUsername(finalUsername)
                .orElseThrow(() -> {
                    log.error("User not found in database: {}", finalUsername);
                    return new UsernameNotFoundException(finalUsername);
                });
    }
}
