package com.cosmicdeflation.cryptogenerator.strategy.ema.condition;

import com.cosmicdeflation.cryptogenerator.dto.OrderDto;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.strategy.ema.StrategyAdditionalData;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractor;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractorException;
import com.cosmicdeflation.cryptogenerator.utils.IntervalUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

import static com.cosmicdeflation.cryptogenerator.strategy.param.ema.EmaStrategyParams.MIN_ITERATIONS_BETWEEN_TWO_POSITIONS_LONG_OR_NULL;
import static com.cosmicdeflation.cryptogenerator.strategy.param.ema.EmaStrategyParams.MIN_ITERATIONS_BETWEEN_TWO_POSITIONS_SHORT_OR_NULL;

@Service
public class LastClosedOrderConditionService extends AbstractConditionService {

    @Autowired
    protected ParameterExtractor parameterExtractor;

    /**
     * Verifica se la condizione sul Gradient è:
     * - DISABLED (parametro disattivato/assente),
     * - MET (condizione soddisfatta => ok),
     * - NOT_MET (condizione non soddisfatta => blocca).
     */
    public ConditionStatus getLastClosedOrderCondition(TradingStrategy tradingStrategy, StrategyAdditionalData strategyData, Date iterationTime, Order.PositionSide positionSide) throws ParameterExtractorException {
        Optional<Integer> minIteration = positionSide.equals(Order.PositionSide.LONG) ? parameterExtractor.extractParam(tradingStrategy.getParams(), MIN_ITERATIONS_BETWEEN_TWO_POSITIONS_LONG_OR_NULL) :
                parameterExtractor.extractParam(tradingStrategy.getParams(), MIN_ITERATIONS_BETWEEN_TWO_POSITIONS_SHORT_OR_NULL);

        // Usiamo il template method della superclasse
        return evaluateCondition(minIteration, () -> {
            OrderDto lastCloseOrder = strategyData.getLastCloseOrder();
            if (lastCloseOrder == null) {
                return false;
            }
            long numberOfElement = IntervalUtils.calculateNumberOfElementByIntervalType(lastCloseOrder.getTimeOfCreation(), iterationTime, tradingStrategy.getIntervalType());
            if (numberOfElement > minIteration.get()) {
                return false;
            } else {
                return true;
            }
        });
    }
}
