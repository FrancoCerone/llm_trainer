package com.cosmicdeflation.cryptogenerator.utils;

import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class RealTimeUtil {

    // Tolleranza in millisecondi (es. 5 secondi)
    private static final long TOLERANCE_MS = 5_000;

    public Date getActualTime() {
        return DateUtils.getUtcNow();
    }

    public boolean isBacktestDate(Date dateToCheck) {
        long now = getActualTime().getTime();
        return dateToCheck.getTime() < now - TOLERANCE_MS;
    }

}
