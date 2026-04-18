package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.entity.User;

import java.util.Map;

public interface PlanLimitService {

    /**
     * Check if user can create a new trading strategy based on their plan limits
     */
    boolean canCreateTradingStrategy(User user);

    /**
     * Check if user can add a new exchange parameter based on their plan limits
     */
    boolean canAddExchangeParameter(User user);

    /**
     * Get current plan limits for a user
     */
    Map<String, Object> getCurrentPlanLimits(User user);

}
