package com.cosmicdeflation.cryptogenerator.strategy.ema.condition;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.strategy.ema.EmaCalculationService;
import com.cosmicdeflation.cryptogenerator.strategy.ema.IterationAdditionalData;
import com.cosmicdeflation.cryptogenerator.strategy.ema.StrategyAdditionalData;
import com.cosmicdeflation.cryptogenerator.strategy.ema.StrategyEvent;
import com.cosmicdeflation.cryptogenerator.strategy.ema.enums.CrossEventType;
import com.cosmicdeflation.cryptogenerator.strategy.ema.position.OpeningEmaPositionParamsDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static com.cosmicdeflation.cryptogenerator.executor.EmaIterationExecutor.*;

@Service
public class CrossConditionService extends AbstractConditionService {

    @Autowired
    private EmaCalculationService emaCalculationService;

    /**
     * Verifica se la condizione Cross NON è soddisfatta (true = NON soddisfatta).
     */
    public ConditionStatus getCrossCondition(StrategyAdditionalData strategyData,
                                             IterationAdditionalData iterationData,
                                             Date iterationTime,
                                             TradingStrategy tradingStrategy,
                                             OpeningEmaPositionParamsDto param) {

        Optional<String> crossTypeToOpenPositionOpt = param.getCrossTypeToOpenPositionOpt();
        return evaluateCondition(crossTypeToOpenPositionOpt, () -> {
            Integer maxIterationsWithinCrossOccurredToOpen = param.getMaxIterationsWithinCrossOccurredToOpen();
            Optional<Decimal> minimumEmaDifferenceInPercentageToOpen = param.getMinimumEmaDifferenceInPercentageToOpen();

            CrossEventType crossTypeToOpenPosition = crossTypeToOpenPositionOpt.map(CrossEventType::valueOf).orElse(null);

            Optional<StrategyEvent> lastCrossEventOpt = getLastCrossEventByType(strategyData, crossTypeToOpenPosition);
            if (lastCrossEventOpt.isEmpty()) {
                return true;
            }
            // Verifichiamo se l'evento è avvenuto nelle ultime maxIterationsWithinCrossOccurredToOpen iterazioni
            if (!ConditionTimeUtil.isEventOccurredInIterations(
                    iterationTime,
                    lastCrossEventOpt.get().getTimeOfEvent(),
                    maxIterationsWithinCrossOccurredToOpen,
                    tradingStrategy
            )) {
                return true;
            }
            // Verifichiamo la differenza minima di Ema, se presente
            if (minimumEmaDifferenceInPercentageToOpen.isPresent()) {
                if (!isEmaDifferenceValid(
                        lastCrossEventOpt.get(),
                        iterationData.getFastEma(),
                        minimumEmaDifferenceInPercentageToOpen.get(),
                        param.getPositionSide()
                )) {
                    return true;
                }
            }
            return false;

        });
    }

    // ----------------------------------------------------
    // Metodi di supporto (spostati qui dal vecchio EmaPositionUtil)
    // ----------------------------------------------------
    private Optional<StrategyEvent> getLastCrossEventByType(StrategyAdditionalData strategyAdditionalData,
                                                            CrossEventType crossEventType) {
        List<StrategyEvent> sortedCrossEventList = getSortedCrossEvents(strategyAdditionalData);
        if (sortedCrossEventList.isEmpty()) {
            return Optional.empty();
        }
        StrategyEvent lastCrossEvent = getLastEvent(sortedCrossEventList);
        if (!isLastEventIsRight(crossEventType, lastCrossEvent)) {
            return Optional.empty();
        }
        return Optional.of(sortedCrossEventList.get(sortedCrossEventList.size() - 1));
    }

    private List<StrategyEvent> getSortedCrossEvents(StrategyAdditionalData strategyData) {
        return Optional.ofNullable(strategyData)
                .map(data -> data.eventListByName(CROSS_EVENT))
                .map(events -> events.stream()
                        .sorted(Comparator.comparing(StrategyEvent::getTimeOfEvent))
                        .collect(Collectors.toList()))
                .orElseGet(ArrayList::new);
    }

    private StrategyEvent getLastEvent(List<StrategyEvent> sortedCrossEvent) {
        return sortedCrossEvent.get(sortedCrossEvent.size() - 1);
    }

    private boolean isLastEventIsRight(CrossEventType crossEventType, StrategyEvent lastCrossEvent) {
        return crossEventType.name().equals(lastCrossEvent.valueByName(EVENT_TYPE));
    }

    private boolean isEmaDifferenceValid(StrategyEvent lastCrossEvent,
                                         double fastEmaValue,
                                         Decimal differenceInPercentageOnLong,
                                         Order.PositionSide positionSide) {

        Decimal emaOnLastCross = new Decimal((double) lastCrossEvent.valueByName(FAST_EMA));
        Decimal emaValueOnGradientEvent = new Decimal(fastEmaValue);

        if (positionSide.equals(Order.PositionSide.LONG)) {
            return emaCalculationService.isDifferenceGreaterThanPercentage(
                    emaOnLastCross,
                    emaValueOnGradientEvent,
                    differenceInPercentageOnLong
            );
        } else {
            return emaCalculationService.isDifferenceGreaterThanPercentage(
                    emaValueOnGradientEvent,
                    emaOnLastCross,
                    differenceInPercentageOnLong
            );
        }
    }
}


