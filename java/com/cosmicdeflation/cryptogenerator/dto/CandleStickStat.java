package com.cosmicdeflation.cryptogenerator.dto;

import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class CandleStickStat {

    public static final String OPEN = "OPEN";
    public static final String CLOSE = "CLOSE";
    public static final String HIGH = "HIGH";
    public static final String LOW = "LOW";
    public static final String VOLUME = "VOLUME";

    private String baseAsset;
    private String quoteAsset;
    private IntervalType interval;
    private Exchange exchange;
    private Market market;
    private Date startDate;
    private Date endDate;
    Map<String, StatElement> stats;

    public StatElement getOpenStat() {
        return stats.get(OPEN);
    }

    public StatElement getCloseStat() {
        return stats.get(CLOSE);
    }

    public StatElement getHighStat() {
        return stats.get(HIGH);
    }

    public StatElement getLowStat() {
        return stats.get(LOW);
    }

    public StatElement getVolumeStat() {
        return stats.get(VOLUME);
    }

}