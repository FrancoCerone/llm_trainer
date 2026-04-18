package com.cosmicdeflation.cryptogenerator.strategy.ema.position;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import lombok.Data;

import java.util.Optional;

@Data
public class OpeningEmaPositionParamsDto {
    private final Optional<Decimal> minimumFastEmaGradientOpt;
    private final Optional<String> crossTypeToOpenPositionOpt;
    private final Integer maxIterationsWithinCrossOccurredToOpen;
    private final Optional<Decimal> minimumEmaDifferenceInPercentageToOpen;
    private final Optional<String> rsiEventToOpenOpt;
    private final Integer maxIterationsWithinRsiOccurredToOpenShort;
    private final Order.PositionSide positionSide;
}

