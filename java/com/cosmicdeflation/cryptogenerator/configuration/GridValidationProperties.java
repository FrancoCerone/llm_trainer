package com.cosmicdeflation.cryptogenerator.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for Grid strategy validation.
 */
@Component
@ConfigurationProperties(prefix = "grid.validation")
@Data
public class GridValidationProperties {

    /**
     * Safety margin percentage for price variation during validation.
     * Used to account for potential price changes between validation time and strategy execution.
     * Default: 20 (meaning ±20% price variation tolerance)
     */
    private int priceMarginPercentage = 20;

}
