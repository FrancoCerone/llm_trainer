package com.cosmicdeflation.cryptogenerator.strategy.ema.condition;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.strategy.ema.IterationAdditionalData;
import com.cosmicdeflation.cryptogenerator.strategy.ema.position.OpeningEmaPositionParamsDto;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GradientConditionService extends AbstractConditionService {

    /**
     * Verifica se la condizione sul Gradient è:
     * - DISABLED (parametro disattivato/assente),
     * - MET (condizione soddisfatta => ok),
     * - NOT_MET (condizione non soddisfatta => blocca).
     */
    public ConditionStatus getGradientCondition(IterationAdditionalData iterationData,
                                                OpeningEmaPositionParamsDto params) {

        Optional<Decimal> minimumFastEmaGradientOpt = params.getMinimumFastEmaGradientOpt();

        // Usiamo il template method della superclasse
        return evaluateCondition(minimumFastEmaGradientOpt, () -> {
            // Se la condizione è abilitata, eseguiamo il controllo specifico
            Optional<Double> fastEmaGradient = Optional.ofNullable(iterationData.getFastEmaGradient());
            if (fastEmaGradient.isEmpty()) {
                // Se manca proprio il gradiente, consideriamo la condizione "non soddisfatta"
                // => la lambda ritorna TRUE (notMeet)
                return true;
            }

            Decimal fastEmaGradientValue = new Decimal(fastEmaGradient.get());
            Decimal minimumFastEmaGradient = minimumFastEmaGradientOpt.get();

            if (params.getPositionSide().equals(Order.PositionSide.LONG)) {
                // La condizione è soddisfatta (true) se fastEmaGradientValue >= minimumFastEmaGradient
                return !fastEmaGradientValue.greaterOrEqualTo(minimumFastEmaGradient);
            } else {
                // Per lo SHORT, la logica potrebbe essere invertita, ad esempio:
                // "soddisfatta" se fastEmaGradientValue <= -0.1? Dipende dalla strategia.
                // Qui ipotizziamo che vogliamo un gradiente "negativo" sotto la soglia.
                return !fastEmaGradientValue.lessThan(minimumFastEmaGradient);
            }
        });
    }
}
