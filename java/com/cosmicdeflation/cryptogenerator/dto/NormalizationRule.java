package com.cosmicdeflation.cryptogenerator.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NormalizationRule {

    public enum Type {
        FLOOR_FIXED,   // multipli di minuti/ore/giorni
        FLOOR_CALENDAR,// allineamento a giorno della settimana o primo del mese
        NOT_IMPLEMENTED
    }

    public enum Unit {
        MINUTES,
        HOURS,
        DAYS
    }

    public enum CalendarAlign {
        MONDAY,
        FIRST_DAY_OF_MONTH
    }

    private Type type;
    private Unit unit;          // utile per FLOOR_FIXED
    private int multiple;       // multiplo di unità per FLOOR_FIXED
    private int offsetHours;    // offset exchange
    private CalendarAlign alignTo; // FLOOR_CALENDAR: MONDAY o FIRST_DAY_OF_MONTH
}
