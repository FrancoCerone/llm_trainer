package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.entity.Plan;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.repository.PlanRepository;
import com.cosmicdeflation.cryptogenerator.repository.TradingStrategyRepository;
import com.cosmicdeflation.cryptogenerator.service.PlanLimitService;
import com.cosmicdeflation.cryptogenerator.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlanLimitServiceImpl implements PlanLimitService {

    private final SubscriptionService subscriptionService;
    private final TradingStrategyRepository tradingStrategyRepository;
    private final PlanRepository planRepository;

    @Override
    public boolean canCreateTradingStrategy(User user) {
        log.debug("Checking if user {} can create trading strategy", user.getId());

        Map<String, Object> limits = getCurrentPlanLimits(user);
        Page<TradingStrategy> strategiesByUser = tradingStrategyRepository.findAllByUser(user, Pageable.ofSize(10));

        Integer maxStrategies = (Integer) limits.get("max_strategies");


        return strategiesByUser.getTotalElements() < maxStrategies;
    }

    @Override
    public boolean canAddExchangeParameter(User user) {
        log.debug("Checking if user {} can add exchange parameter", user.getId());
        log.warn("Per adesso sempre TURE, da implementare!!!");
        return true;
    }

    @Override
    public Map<String, Object> getCurrentPlanLimits(User user) {
        log.debug("Getting current plan limits for user {}", user.getId());

        try {
            var subscriptionDto = subscriptionService.getActiveSubscription(user);
            Plan plan = planRepository.findById(subscriptionDto.getPlanId())
                    .orElseThrow(() -> new RuntimeException("Plan not found"));

            return plan.getLimits() != null ? plan.getLimits() : new HashMap<>();
        } catch (Exception e) {
            log.warn("Could not get plan limits for user {}, returning empty limits", user.getId());
            return new HashMap<>();
        }
    }


}
