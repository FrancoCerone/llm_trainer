package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.dto.SubscriptionDto;
import com.cosmicdeflation.cryptogenerator.entity.User;

import java.util.List;

public interface SubscriptionService {

    /**
     * Create a trial subscription for a new user
     */
    SubscriptionDto createTrialSubscription(User user);

    /**
     * Get active subscription for a user
     */
    SubscriptionDto getActiveSubscription(User user);

    /**
     * Get all subscriptions for a user
     */
    List<SubscriptionDto> getUserSubscriptions(User user);

    /**
     * Check if user has active subscription
     */
    boolean hasActiveSubscription(User user);

    /**
     * Update subscription status (e.g., mark as expired)
     */
    SubscriptionDto updateSubscriptionStatus(Integer subscriptionId, String status);
}

