package com.cosmicdeflation.cryptogenerator.strategy.ema;

import com.cosmicdeflation.cryptogenerator.dto.OrderDto;
import com.cosmicdeflation.cryptogenerator.enums.TrendType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.lang.Nullable;

import java.util.*;

@ToString(callSuper = true)
@NoArgsConstructor
@Getter
@Setter
public class StrategyAdditionalData {

    TrendType trendType;
    List<OrderDto> openedOrder;
    OrderDto lastCloseOrder;

    Map<String, List<StrategyEvent>> nameToStrategyEvent = new HashMap<>();

    public Optional<StrategyEvent> findLastEventByName(String eventName) {
        return Optional.ofNullable(nameToStrategyEvent.get(eventName))
                .flatMap(eventList -> eventList.stream()
                        .max(Comparator.comparing(StrategyEvent::getTimeOfEvent)));
    }


    public void setStrategyEventByName(String eventName, StrategyEvent strategyEvent) {
        List<StrategyEvent> strategyEvents = eventListByName(eventName);
        strategyEvents.clear();
        strategyEvents.add(strategyEvent);
    }

    @Nullable
    public List<StrategyEvent> eventListByName(String eventName) {
        if (nameToStrategyEvent.get(eventName) == null) {
            nameToStrategyEvent.put(eventName, new ArrayList<>());
        }
        return nameToStrategyEvent.get(eventName);
    }

}


