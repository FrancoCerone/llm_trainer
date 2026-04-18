package com.cosmicdeflation.cryptogenerator.service.validation;

import com.cosmicdeflation.cryptogenerator.dto.StrategyType;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Registry that collects all StrategyTypeValidator beans and provides
 * access to validators based on strategy type.
 */
@Component
public class StrategyValidatorRegistry {

    private final Map<StrategyType, List<StrategyTypeValidator>> validatorsByType;

    public StrategyValidatorRegistry(List<StrategyTypeValidator> validators) {
        this.validatorsByType = validators.stream()
                .collect(Collectors.groupingBy(StrategyTypeValidator::getSupportedType));
    }

    /**
     * Returns all validators that support the given strategy type.
     * @param strategyType the strategy type
     * @return list of validators for the given type, or empty list if none found
     */
    public List<StrategyTypeValidator> getValidators(StrategyType strategyType) {
        return Optional.ofNullable(validatorsByType.get(strategyType))
                .orElse(Collections.emptyList());
    }

    /**
     * Checks if there are any validators registered for the given strategy type.
     * @param strategyType the strategy type
     * @return true if at least one validator is registered
     */
    public boolean hasValidators(StrategyType strategyType) {
        return validatorsByType.containsKey(strategyType) &&
               !validatorsByType.get(strategyType).isEmpty();
    }
}
