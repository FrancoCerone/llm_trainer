package com.cosmicdeflation.cryptogenerator.strategy.ema;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@NoArgsConstructor
@Getter
@Setter
public class StrategyEvent {
    Date timeOfEvent;

    double closingPrice;
    Map<String, Object> values = new HashMap<>();

    public void putValue(String infoName, Object value) {
        values.put(infoName, value);
    }

    public Object valueByName(String infoName) {
        return values.get(infoName);
    }

    public static int countEventsAfterDate(List<StrategyEvent> events, Date startDate) {
        int count = 0;
        for (StrategyEvent event : events) {
            if (event.getTimeOfEvent().compareTo(startDate) >= 0) {
                count++;
            }
        }
        return count;
    }
}
