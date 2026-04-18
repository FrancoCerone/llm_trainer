package com.cosmicdeflation.cryptogenerator.rest;

import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.service.AuthenticationService;
import com.cosmicdeflation.cryptogenerator.service.PlanLimitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/plan-limits")
@RequiredArgsConstructor
@Slf4j
public class PlanLimitController {

    private final PlanLimitService planLimitService;
    private final AuthenticationService authenticationService;

    @GetMapping("/can-create-strategy")
    public ResponseEntity<Boolean> canCreateTradingStrategy() {
        log.info("Checking if user can create trading strategy");

        User user = authenticationService.getAuthenticatedUser();
        boolean canCreate = planLimitService.canCreateTradingStrategy(user);

        return ResponseEntity.ok(canCreate);
    }

    @GetMapping("/can-add-exchange")
    public ResponseEntity<Boolean> canAddExchangeParameter() {
        log.info("Checking if user can add exchange parameter");

        User user = authenticationService.getAuthenticatedUser();
        boolean canAdd = planLimitService.canAddExchangeParameter(user);

        return ResponseEntity.ok(canAdd);
    }

    @GetMapping("/current-limits")
    public ResponseEntity<Map<String, Object>> getCurrentPlanLimits() {
        log.info("Getting current plan limits for user");

        User user = authenticationService.getAuthenticatedUser();
        Map<String, Object> limits = planLimitService.getCurrentPlanLimits(user);

        return ResponseEntity.ok(limits);
    }

}
