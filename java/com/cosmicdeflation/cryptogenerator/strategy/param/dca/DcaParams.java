package com.cosmicdeflation.cryptogenerator.strategy.param.dca;

import com.cosmicdeflation.cryptogenerator.dto.StrategyType;
import com.cosmicdeflation.cryptogenerator.strategy.param.IntegerParam;
import com.cosmicdeflation.cryptogenerator.strategy.param.StrategyParam;
import com.cosmicdeflation.cryptogenerator.strategy.param.StringParam;

import java.util.Optional;

public class DcaParams implements StrategyParam {

    public static final StringParam CRON_EXPRESSION_PARAM_OR_NULL = new StringParam("CRON_EXPRESSION", "Define cron spring expression", true);
    public static final StringParam POSITION_SIDE_PARAM_OR_NULL = new StringParam("POSITION_SIDE_PARAM_OR_NULL", "Define the positionSide Both/Long/Short", true);
    public static final IntegerParam LEVER_RATE_PARAM_OR_NULL = new IntegerParam("LEVER_RATE", "Define the LEVER_RATE", true);


    // Nuova policy per decidere quando acquistare
    public static final StringParam CONVENIENCE_POLICY = new StringParam("CONVENIENCE_POLICY", "Convenience evaluation policy", true);


    @Override
    public StrategyType getType() {
        return StrategyType.DCA;
    }


    public enum ConveniencePolicy {
        BELOW_EMA,
        RSI_OVERSOLD,
        MOMENTUM_DROP,
        MINIMUM_LAST_N_DAYS;

        public static Optional<ConveniencePolicy> fromString(String s) {
            try {
                return Optional.of(ConveniencePolicy.valueOf(s.toUpperCase()));
            } catch (IllegalArgumentException e) {
                return Optional.empty();
            }
        }
    }
}
