package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.dto.SubscriptionDto;
import com.cosmicdeflation.cryptogenerator.entity.Plan;
import com.cosmicdeflation.cryptogenerator.entity.Subscription;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.enums.SubscriptionStatus;
import com.cosmicdeflation.cryptogenerator.factory.SubscriptionFactory;
import com.cosmicdeflation.cryptogenerator.repository.PlanRepository;
import com.cosmicdeflation.cryptogenerator.repository.SubscriptionRepository;
import com.cosmicdeflation.cryptogenerator.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;

    @Override
    public SubscriptionDto createTrialSubscription(User user) {
        log.info("Creating trial subscription for user: {}", user.getId());

        // Get trial plan
        Plan trialPlan = planRepository.findByName("trial")
                .orElseThrow(() -> new RuntimeException("Trial plan not found"));

        // Calculate end date
        Date startDate = new Date();
        Date endDate = calculateEndDate(startDate, trialPlan.getDurationDays());

        // Create subscription
        Subscription subscription = Subscription.builder()
                .user(user)
                .plan(trialPlan)
                .startDate(startDate)
                .endDate(endDate)
                .status(SubscriptionStatus.ACTIVE)
                .build();

        Subscription savedSubscription = subscriptionRepository.save(subscription);
        log.info("Created trial subscription with id: {} for user: {}", savedSubscription.getId(), user.getId());

        return SubscriptionFactory.create(savedSubscription);
    }

    @Override
    public SubscriptionDto getActiveSubscription(User user) {
        log.info("Getting active subscription for user: {}", user.getId());

        Subscription subscription = subscriptionRepository.findByUserAndStatus(user, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException("No active subscription found for user: " + user.getId()));

        return SubscriptionFactory.create(subscription);
    }

    @Override
    public List<SubscriptionDto> getUserSubscriptions(User user) {
        log.info("Getting all subscriptions for user: {}", user.getId());

        List<Subscription> subscriptions = subscriptionRepository.findByUserOrderByStartDateDesc(user);

        return subscriptions.stream()
                .map(SubscriptionFactory::create)
                .collect(Collectors.toList());
    }

    @Override
    public boolean hasActiveSubscription(User user) {
        return subscriptionRepository.existsByUserAndStatus(user, SubscriptionStatus.ACTIVE);
    }

    @Override
    public SubscriptionDto updateSubscriptionStatus(Integer subscriptionId, String status) {
        log.info("Updating subscription status: {} for subscription: {}", status, subscriptionId);

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new RuntimeException("Subscription not found: " + subscriptionId));

        subscription.setStatus(SubscriptionStatus.valueOf(status.toUpperCase()));
        Subscription updatedSubscription = subscriptionRepository.save(subscription);

        return SubscriptionFactory.create(updatedSubscription);
    }

    private Date calculateEndDate(Date startDate, Integer durationDays) {
        if (durationDays == null) {
            return null; // No expiration
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startDate);
        calendar.add(Calendar.DAY_OF_MONTH, durationDays);
        return calendar.getTime();
    }
}

