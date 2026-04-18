package com.cosmicdeflation.cryptogenerator.utils;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Log4j2
@Service
public class PercentageCalculatorWithReductionFactor {

    public Decimal calculatePercentage(int counter, Decimal percentage, Decimal reductionFactor) {

        if (counter == 0) {
            return percentage;
        } else if (percentage.greaterThan(new Decimal(0))) {

            for (int i = 1; i <= counter; i++) {
                percentage = percentage.subtract(percentage.multiply(reductionFactor));
            }
            return percentage;
        } else {
            return new Decimal(0.0); // Se percentage <= 0, restituisce 0.0
        }
    }

}


