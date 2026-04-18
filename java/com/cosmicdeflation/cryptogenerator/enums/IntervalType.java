package com.cosmicdeflation.cryptogenerator.enums;

public enum IntervalType {
    ONE_MINUTE(60000L),
    THREE_MINUTES(IntervalType.ONE_MINUTE.milliseconds * 3),
    FIVE_MINUTES(IntervalType.ONE_MINUTE.milliseconds * 5),
    FIFTEEN_MINUTES(IntervalType.ONE_MINUTE.milliseconds * 15),
    HALF_HOURLY(IntervalType.ONE_MINUTE.milliseconds * 30),
    HOURLY(IntervalType.ONE_MINUTE.milliseconds * 60),
    TWO_HOURLY(IntervalType.HOURLY.milliseconds * 2),
    FOUR_HOURLY(IntervalType.HOURLY.milliseconds * 4),
    SIX_HOURLY(IntervalType.HOURLY.milliseconds * 6),
    EIGHT_HOURLY(IntervalType.HOURLY.milliseconds * 8),
    TWELVE_HOURLY(IntervalType.HOURLY.milliseconds * 12),
    DAILY(IntervalType.HOURLY.milliseconds * 24),
    THREE_DAILY(IntervalType.DAILY.milliseconds * 3),
    WEEKLY(IntervalType.DAILY.milliseconds * 7),
    MONTHLY(IntervalType.DAILY.milliseconds * 30),;


    private final long milliseconds;

    IntervalType(long milliseconds) {
        this.milliseconds = milliseconds;
    }

    public long milliseconds() {
        return this.milliseconds;
    }
}
