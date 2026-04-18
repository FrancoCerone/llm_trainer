package com.cosmicdeflation.cryptogenerator.strategy.param.ema;

import com.cosmicdeflation.cryptogenerator.dto.StrategyType;
import com.cosmicdeflation.cryptogenerator.strategy.param.*;

public class EmaStrategyParams implements StrategyParam {


    public static final IntegerParam LEVERAGE = new IntegerParam("LEVERAGE", "leverage", true);

    public static final IntegerParam FAST_SAMPLER = new IntegerParam("FAST_SAMPLER", "Fast Sampler");
    public static final IntegerParam SLOW_SAMPLER = new IntegerParam("SLOW_SAMPLER", "Slow Sampler");
    public static final IntegerParam RSI_PERIOD = new IntegerParam("RSI_PERIOD", "RSI Period");
    public static final IntegerParam RSI_DOWN_THRESHOLD = new IntegerParam("RSI_DOWN_THRESHOLD", "RSI Down Threshold");
    public static final IntegerParam RSI_HEIGHT_THRESHOLD = new IntegerParam("RSI_HEIGHT_THRESHOLD", "RSI Height Threshold");
    public static final DecimalParam REDUCTION_FACTOR_FOR_TAKE_PROFIT_FOR_EACH_CROSS = new DecimalParam("REDUCTION_FACTOR_FOR_TAKE_PROFIT_FOR_EACH_CROSS",
            "Reduction Factor for Take Profit for each cross");
    public static final DecimalParam REDUCTION_FACTOR_FOR_STOP_LOSS_FOR_EACH_CROSS = new DecimalParam("REDUCTION_FACTOR_FOR_STOP_LOSS_FOR_EACH_CROSS", "Reduction Factor for Stop Loss for each cross");

    public static final IntegerParam MIN_ITERATIONS_BETWEEN_TWO_POSITIONS_LONG_OR_NULL = new IntegerParam("MIN_ITERATIONS_BETWEEN_TWO_POSITIONS_LONG_OR_NULL", "Min iterations between two positions (long)", true);
    public static final IntegerParam MIN_ITERATIONS_BETWEEN_TWO_POSITIONS_SHORT_OR_NULL = new IntegerParam("MIN_ITERATIONS_BETWEEN_TWO_POSITIONS_SHORT_OR_NULL", "Min iterations between two positions (short)", true);

    //LONG
    public static final DecimalParam MINIMUM_POSITIVE_GRADIENT_ON_FAST_EMA_TO_OPEN_LONG_OR_NULL = new DecimalParam("MINIMUM_POSITIVE_GRADIENT_ON_FAST_EMA_TO_OPEN_LONG_OR_NULL", "Minimum Gradient on Fast EMA to Open Operation", true);
    public static final StringParam CROSS_TYPE_TO_OPEN_LONG_OR_NULL = new StringParam("CROSS_TYPE_TO_OPEN_LONG_OR_NULL", "Cross type to open long", true);
    public static final IntegerParam MAX_ITERATIONS_WITHIN_CROSS_OCCURRED_TO_OPEN_LONG = new IntegerParam("MAX_ITERATIONS_WITHIN_CROSS_OCCURRED_TO_OPEN_LONG", "Max iterations within cross occurred to open long");
    public static final DecimalParam MINIMUM_EMA_DIFFERENCE_IN_PERCENTAGE_TO_OPEN_LONG_OR_NULL = new DecimalParam("MINIMUM_EMA_DIFFERENCE_IN_PERCENTAGE_TO_OPEN_LONG_OR_NULL", "Difference in Percentage for Long", true);
    public static final StringParam RSI_EVENT_TO_OPEN_LONG_OR_NULL = new StringParam("RSI_EVENT_TO_OPEN_LONG_OR_NULL", "Rsi event to open long", true);
    public static final IntegerParam MAX_ITERATIONS_WITHIN_RSI_OCCURRED_TO_OPEN_LONG = new IntegerParam("MAX_ITERATIONS_WITHIN_RSI_OCCURRED_TO_OPEN_LONG", "Max iterations within rsi occurred to open long");
    public static final DecimalParam TAKE_PROFIT_ON_OPERATION_LONG = new DecimalParam("TAKE_PROFIT_ON_OPERATION_LONG", "Take Profit on Operation");
    public static final DecimalParam STOP_LOSS_ON_OPERATION_LONG = new DecimalParam("STOP_LOSS_ON_OPERATION_LONG", "Stop Loss on Operation");
    public static final BooleanParam SMART_CLOSE_ON_LONG_OR_NULL = new BooleanParam("SMART_CLOSE_ON_LONG_OR_NULL", "use smart condition to close long", true);


    public static final DecimalParam MINIMUM_NEGATIVE_GRADIENT_ON_FAST_EMA_TO_OPEN_SHORT_OR_NULL = new DecimalParam("MINIMUM_NEGATIVE_GRADIENT_ON_FAST_EMA_TO_OPEN_SHORT_OR_NULL", "Minimum Negative on Fast EMA to Open Operation", true);
    public static final StringParam CROSS_TYPE_TO_OPEN_SHORT_OR_NULL = new StringParam("CROSS_TYPE_TO_OPEN_SHORT_OR_NULL", "Cross type to open short", true);
    public static final IntegerParam MAX_ITERATIONS_WITHIN_CROSS_OCCURRED_TO_OPEN_SHORT = new IntegerParam("MAX_ITERATIONS_WITHIN_CROSS_OCCURRED_TO_OPEN_SHORT", "Max iterations within cross occurred to open  short");
    public static final DecimalParam MINIMUM_EMA_DIFFERENCE_IN_PERCENTAGE_TO_OPEN_SHORT_OR_NULL = new DecimalParam("MINIMUM_EMA_DIFFERENCE_IN_PERCENTAGE_TO_OPEN_SHORT_OR_NULL", "Difference in Percentage for SHORT", true);
    public static final StringParam RSI_EVENT_TO_OPEN_SHORT_OR_NULL = new StringParam("RSI_EVENT_TO_OPEN_SHORT_OR_NULL", "RSI_EVENT_TO_OPEN_SHORT", true);
    public static final IntegerParam MAX_ITERATIONS_WITHIN_RSI_OCCURRED_TO_OPEN_SHORT = new IntegerParam("MAX_ITERATIONS_WITHIN_RSI_OCCURRED_TO_OPEN_SHORT", "Max iterations since cross to open short");
    public static final DecimalParam TAKE_PROFIT_ON_OPERATION_SHORT = new DecimalParam("TAKE_PROFIT_ON_OPERATION_SHORT", "Take Profit on Operation");
    public static final DecimalParam STOP_LOSS_ON_OPERATION_SHORT = new DecimalParam("STOP_LOSS_ON_OPERATION_SHORT", "Stop Loss on Operation");
    public static final BooleanParam SMART_CLOSE_ON_SHORT_OR_NULL = new BooleanParam("SMART_CLOSE_ON_SHORT_OR_NULL", "use smart condition to close short", true);


    @Override
    public StrategyType getType() {
        return StrategyType.EMA_FAST_SLOW;
    }
}
