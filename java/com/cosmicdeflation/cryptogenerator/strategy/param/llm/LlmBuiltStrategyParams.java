package com.cosmicdeflation.cryptogenerator.strategy.param.llm;

import com.cosmicdeflation.cryptogenerator.dto.StrategyType;
import com.cosmicdeflation.cryptogenerator.strategy.param.StringParam;
import com.cosmicdeflation.cryptogenerator.strategy.param.StrategyParam;

/**
 * Parameters for {@link StrategyType#LLM_BUILT} strategies (MVEL produced from the prompt and persisted).
 */
public class LlmBuiltStrategyParams implements StrategyParam {

    public static final StringParam MVEL_CODE = new StringParam(
            "mvelCode",
            "Generated MVEL script (stored on first iteration and reused on subsequent runs)",
            true);

    public static final StringParam USER_PROMPT = new StringParam(
            "userPrompt",
            "Natural-language prompt; used only when mvelCode is not yet present",
            true);

    @Override
    public StrategyType getType() {
        return StrategyType.LLM_BUILT;
    }
}
