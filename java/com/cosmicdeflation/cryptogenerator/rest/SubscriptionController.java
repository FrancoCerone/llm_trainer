package com.cosmicdeflation.cryptogenerator.rest;

import com.cosmicdeflation.cryptogenerator.dto.SubscriptionDto;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.service.AuthenticationService;
import com.cosmicdeflation.cryptogenerator.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
@Slf4j
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final AuthenticationService authenticationService;

    @GetMapping("/current")
    public ResponseEntity<SubscriptionDto> getCurrentSubscription() {
        log.info("Getting current subscription for authenticated user");
        
        User user = authenticationService.getAuthenticatedUser();
        SubscriptionDto subscription = subscriptionService.getActiveSubscription(user);
        
        return ResponseEntity.ok(subscription);
    }

    @GetMapping("/user")
    public ResponseEntity<List<SubscriptionDto>> getUserSubscriptions() {
        log.info("Getting all subscriptions for authenticated user");
        
        User user = authenticationService.getAuthenticatedUser();
        List<SubscriptionDto> subscriptions = subscriptionService.getUserSubscriptions(user);
        
        return ResponseEntity.ok(subscriptions);
    }

    @GetMapping("/has-active")
    public ResponseEntity<Boolean> hasActiveSubscription() {
        log.info("Checking if authenticated user has active subscription");
        
        User user = authenticationService.getAuthenticatedUser();
        boolean hasActive = subscriptionService.hasActiveSubscription(user);
        
        return ResponseEntity.ok(hasActive);
    }

    @PutMapping("/{subscriptionId}/status")
    public ResponseEntity<SubscriptionDto> updateSubscriptionStatus(
            @PathVariable Integer subscriptionId,
            @RequestParam String status) {
        log.info("Updating subscription status: {} for subscription: {}", status, subscriptionId);
        
        SubscriptionDto updatedSubscription = subscriptionService.updateSubscriptionStatus(subscriptionId, status);
        
        return ResponseEntity.ok(updatedSubscription);
    }
}
