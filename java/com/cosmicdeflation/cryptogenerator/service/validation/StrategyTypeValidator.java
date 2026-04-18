package com.cosmicdeflation.cryptogenerator.service.validation;

import com.cosmicdeflation.cryptogenerator.dto.CreateStrategyRequest;
import com.cosmicdeflation.cryptogenerator.dto.StrategyType;
import com.cosmicdeflation.cryptogenerator.service.impl.StrategyValidationException;

/**
 * Interface for strategy-type-specific validators.
 * Implementations should validate specific constraints for each strategy type.
 */
public interface StrategyTypeValidator {

    /**
     * Returns the strategy type this validator supports.
     * @return the supported StrategyType
     */
    StrategyType getSupportedType();

    /**
     * Validates the strategy creation request.
     * @param request the strategy creation request to validate
     * @throws StrategyValidationException if validation fails
     */
    void validate(CreateStrategyRequest request) throws StrategyValidationException;
}
