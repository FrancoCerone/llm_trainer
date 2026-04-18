package com.cosmicdeflation.cryptogenerator.strategy.ema;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.rest.deserialized.DecimalDeserializer;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.log4j.Log4j2;
import org.springframework.lang.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// TODO: mettere come tipo di classe
@ToString(callSuper = true)
@NoArgsConstructor
@Getter
@Setter
@Log4j2
public class IterationAdditionalData {

    double slowEma;
    double fastEma;
    double rsi;
    double closingPrice;
    boolean crossHappened;
    boolean shortOperationOpened;
    boolean longOperationOpened;
    Double fastEmaGradient;
    Map<String, StrategyEvent> strategyEvents = new HashMap<>();

    StrategyAdditionalData strategyAdditionalData;


    public static String serialize(IterationAdditionalData iterationAdditionalData) throws Exception {
        try {
            ObjectMapper mapper = new ObjectMapper();
            // Serialize IterationAdditionalData

            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(iterationAdditionalData);
        } catch (JsonProcessingException e) {
            // In This case tha application must be restarted!
            throw new Exception("Error during deserializing IterationAdditionalData!", e);
        }
    }

    public static IterationAdditionalData deserialize(StrategyIteration i) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addDeserializer(Decimal.class, new DecimalDeserializer());
        mapper.registerModule(module);
        if (i.getStrategyIterationLogList() != null && !i.getStrategyIterationLogList().isEmpty() && i.getStrategyIterationLogList().get(0).getAdditionalData() != null) {
            return mapper.readValue(i.getStrategyIterationLogList().get(0).getAdditionalData(), IterationAdditionalData.class);
        } else {
            return new IterationAdditionalData();
        }
    }

    @Nullable
    public StrategyEvent strategyEventByName(String strategyEventEnum) {
        return strategyEvents.get(strategyEventEnum);
    }

    public Optional<StrategyEvent> getStrategyEventByType(String eventName) {
        StrategyEvent strategyEvent = strategyEventByName(eventName);
        if (strategyEvent == null) {
            return Optional.empty();
        } else {
            return Optional.of(strategyEvent);

        }
    }
}
