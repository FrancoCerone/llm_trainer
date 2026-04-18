package com.cosmicdeflation.cryptogenerator.executor;

import com.cosmicdeflation.cryptogenerator.dto.StrategyType;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.IterationException;
import com.cosmicdeflation.cryptogenerator.exception.OrderException;
import com.cosmicdeflation.cryptogenerator.mvel.MvelCodeGenerationException;
import com.cosmicdeflation.cryptogenerator.mvel.MvelCodeGenerator;
import com.cosmicdeflation.cryptogenerator.mvel.MVELExecutionException;
import com.cosmicdeflation.cryptogenerator.mvel.MVELExecutorUtil;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractorException;
import com.cosmicdeflation.cryptogenerator.strategy.param.llm.LlmBuiltStrategyParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Strategia dinamica: codice MVEL salvato in {@code params.mvelCode}, generato una sola volta da {@code params.userPrompt}.
 */
@Slf4j
@Component
public class LLMBuiltIterationExecutor extends AbstractIterationExecutor {

    private final MvelCodeGenerator mvelCodeGenerator;

    public LLMBuiltIterationExecutor(MvelCodeGenerator mvelCodeGenerator) {
        this.mvelCodeGenerator = mvelCodeGenerator;
    }

    @Override
    public StrategyType getStrategyType() {
        return StrategyType.LLM_BUILT;
    }

    @Override
    protected StrategyIteration doIteration(StrategyIteration iteration)
            throws IterationException, ParameterExtractorException, OrderException {
        TradingStrategy strategy = iteration.getTradingStrategy();
        Map<String, Object> params = strategy.getParams();
        if (params == null) {
            params = new HashMap<>();
            strategy.setParams(params);
        }
        return executeDynamicLogic(iteration, params);
    }

    protected StrategyIteration executeDynamicLogic(StrategyIteration iteration, Map<String, Object> params)
            throws IterationException {
        String code = resolveMvelCode(iteration, params);
        if (code == null) {
            String prompt = requireUserPrompt(params, iteration);
            try {
                code = mvelCodeGenerator.generate(prompt);
            } catch (MvelCodeGenerationException e) {
                throw new IterationException(
                        iteration.getTimeOfIteration(),
                        "MVEL generation failed: " + e.getMessage(),
                        e);
            }
            params.put(LlmBuiltStrategyParams.MVEL_CODE.getName(), code);
            log.info("Generated MVEL for strategy id={} (prompt length={}):\n{}",
                    iteration.getTradingStrategy().getId(),
                    prompt.length(),
                    code);
        }

        Map<String, Object> context = new HashMap<>();
        context.put("iteration", iteration);
        context.put("params", params);

        try {
            Object raw = MVELExecutorUtil.execute(code, context);
            if (!(raw instanceof StrategyIteration)) {
                throw new IterationException(
                        iteration.getTimeOfIteration(),
                        "MVEL must return StrategyIteration, got "
                                + (raw == null ? "null" : raw.getClass().getName()));
            }
            return (StrategyIteration) raw;
        } catch (MVELExecutionException e) {
            throw new IterationException(
                    iteration.getTimeOfIteration(),
                    "MVEL error: " + e.getMessage(),
                    e);
        }
    }

    private static String resolveMvelCode(StrategyIteration iteration, Map<String, Object> params)
            throws IterationException {
        Object raw = params.get(LlmBuiltStrategyParams.MVEL_CODE.getName());
        if (raw == null) {
            return null;
        }
        if (!(raw instanceof String)) {
            throw new IterationException(
                    iteration.getTimeOfIteration(),
                    "Parameter '" + LlmBuiltStrategyParams.MVEL_CODE.getName() + "' must be a string when present");
        }
        String code = ((String) raw).trim();
        return code.isEmpty() ? null : code;
    }

    private static String requireUserPrompt(Map<String, Object> params, StrategyIteration iteration)
            throws IterationException {
        Object raw = params.get(LlmBuiltStrategyParams.USER_PROMPT.getName());
        if (!(raw instanceof String)) {
            throw new IterationException(
                    iteration.getTimeOfIteration(),
                    "Parameter '" + LlmBuiltStrategyParams.USER_PROMPT.getName() + "' must be a non-null string when '"
                            + LlmBuiltStrategyParams.MVEL_CODE.getName() + "' is absent");
        }
        String prompt = ((String) raw).trim();
        if (prompt.isEmpty()) {
            throw new IterationException(
                    iteration.getTimeOfIteration(),
                    "Parameter '" + LlmBuiltStrategyParams.USER_PROMPT.getName() + "' must not be blank when '"
                            + LlmBuiltStrategyParams.MVEL_CODE.getName() + "' is absent");
        }
        return prompt;
    }

    @Override
    protected void onStrategyTerminated(TradingStrategy strategy, StrategyIteration iteration) {
        // Nessuna chiusura ordine dedicata: la logica è nel codice MVEL.
    }
}
