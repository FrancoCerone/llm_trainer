package com.cosmicdeflation.cryptogenerator.strategy.ema;


import com.cosmicdeflation.cryptogenerator.strategy.ema.enums.RsiEventType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@NoArgsConstructor
@Getter
@Setter
public class RsiEvent {
    Date timeOfEvent;
    RsiEventType eventType;
    double rsiMaxValue;
    double rsi;

    public RsiEvent(Date timeOfEvent) {
        this.timeOfEvent = timeOfEvent;
    }
}
