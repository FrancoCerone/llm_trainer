package com.cosmicdeflation.cryptogenerator.strategy.param.momentum;

import com.cosmicdeflation.cryptogenerator.dto.StrategyType;
import com.cosmicdeflation.cryptogenerator.strategy.param.BooleanParam;
import com.cosmicdeflation.cryptogenerator.strategy.param.DecimalParam;
import com.cosmicdeflation.cryptogenerator.strategy.param.IntegerParam;
import com.cosmicdeflation.cryptogenerator.strategy.param.StrategyParam;

public class MomentumCandlestickStrategyParams implements StrategyParam {

    public static final IntegerParam CONSECUTIVE_CANDLES =
            new IntegerParam("CONSECUTIVE_CANDLES", "Number of consecutive candles required");

    public static final DecimalParam MIN_BODY_PERCENTAGE =
            new DecimalParam("MIN_BODY_PERCENTAGE", "Minimum body percentage on latest candle");

    public static final DecimalParam TAKE_PROFIT_ON_OPERATION_LONG =
            new DecimalParam("TAKE_PROFIT_ON_OPERATION_LONG", "Take profit percentage for LONG");

    public static final DecimalParam STOP_LOSS_ON_OPERATION_LONG =
            new DecimalParam("STOP_LOSS_ON_OPERATION_LONG", "Stop loss percentage for LONG");

    public static final DecimalParam TAKE_PROFIT_ON_OPERATION_SHORT =
            new DecimalParam("TAKE_PROFIT_ON_OPERATION_SHORT", "Take profit percentage for SHORT");

    public static final DecimalParam STOP_LOSS_ON_OPERATION_SHORT =
            new DecimalParam("STOP_LOSS_ON_OPERATION_SHORT", "Stop loss percentage for SHORT");

    public static final IntegerParam LEVERAGE =
            new IntegerParam("LEVERAGE", "Leverage for opened position", true);

    public static final IntegerParam MIN_ITERATIONS_BETWEEN_TWO_POSITIONS =
            new IntegerParam("MIN_ITERATIONS_BETWEEN_TWO_POSITIONS", "Minimum iterations between two opened positions", true);

    public static final BooleanParam VALIDATE_CURRENT_CANDLE_COLOR =
            new BooleanParam("VALIDATE_CURRENT_CANDLE_COLOR", "Validate current candle color before opening position", true);

    public static final SequenceOpenActionParam ACTION_ON_SEQUENCE_GREEN =
            new SequenceOpenActionParam(
                    "ACTION_ON_SEQUENCE_GREEN",
                    "What to open when the momentum sequence is all green candles (default: OPEN_SHORT)",
                    true);

    public static final SequenceOpenActionParam ACTION_ON_SEQUENCE_RED =
            new SequenceOpenActionParam(
                    "ACTION_ON_SEQUENCE_RED",
                    "What to open when the momentum sequence is all red candles (default: OPEN_LONG)",
                    true);

    @Override
    public StrategyType getType() {
        return StrategyType.MOMENTUM_CANDLESTICK;
    }
}
