package com.cosmicdeflation.cryptogenerator.utils;

import com.cosmicdeflation.cryptogenerator.dto.NormalizationRule;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;

public class IntervalUtils {

    public static final IntervalType DEFAULT_INTERVAL_TYPE = IntervalType.ONE_MINUTE;

    private IntervalUtils() {
    }


    public static Date getBeforeTimeByInterval(Date date, IntervalType intervalType, int numberofPrecInterval) {
        Date resultDate = date;
        for (int i = 0; i < numberofPrecInterval; i++) {
            resultDate = getBeforeTimeByInterval(resultDate, intervalType);
        }
        return DateUtils.convertToUtcDate(resultDate.getTime());
    }

    public static Date getBeforeTimeByInterval(Date date, IntervalType intervalType) {
        return DateUtils.convertToUtcDate(getBeforeTimeByInterval(date.getTime(), intervalType));
    }

    public static long getBeforeTimeByInterval(long longTime, IntervalType intervalType) {
        long multiplierByInterval = intervalType.milliseconds();
        return longTime - multiplierByInterval;
    }

    public static long calculateNumberOfElementByIntervalType(Long startTime, Long endTime, IntervalType interval) {
        if (getDifferenceInMs(startTime, endTime) > interval.milliseconds()) {
            return Long.divideUnsigned(getDifferenceInMs(startTime, endTime), interval.milliseconds());
        } else {
            return 1;
        }
    }

    public static long calculateNumberOfElementByIntervalType(Date strategyStart, Date strategyEnd, IntervalType interval) {
        Long longStrategyStart = DateUtils.convertToTimeLong(strategyStart);
        Long longStrategyEnd = DateUtils.convertToTimeLong(strategyEnd);

        return calculateNumberOfElementByIntervalType(longStrategyStart, longStrategyEnd, interval);
    }

    public static Long getDifferenceInMs(long startTime, long endTime) {
        return endTime - startTime;
    }

    public static long normalizeLongByIntervalType(NormalizationRule normalizationRule, Long dateLong, IntervalType intervalType) {
        return normalizeByRule(dateLong, intervalType, normalizationRule);
    }


    public static Date normalizeDateByIntervalType(NormalizationRule normalizationRule, Date date, IntervalType intervalType) {
        return DateUtils.convertToUtcDate(normalizeLongByIntervalType(normalizationRule, date.getTime(), intervalType));
    }

    public static Date addTime(Date date, IntervalType intervalType) {
        long milliseconds = intervalType.milliseconds();
        long timeInMillisecond = date.getTime() + milliseconds;
        return DateUtils.convertToUtcDate(timeInMillisecond);
    }

    public static Date removeTime(Date date, IntervalType intervalType) {
        long milliseconds = intervalType.milliseconds();
        long timeInMillisecond = date.getTime() - milliseconds;
        return DateUtils.convertToUtcDate(timeInMillisecond);
    }

    private static long normalizeByRule(long timestamp, IntervalType interval, NormalizationRule normalizationRule) {

        switch (normalizationRule.getType()) {
            case FLOOR_FIXED:
                long intervalMs;
                int multiple = normalizationRule.getMultiple() == 0 ? 1 : normalizationRule.getMultiple();
                switch (normalizationRule.getUnit()) {
                    case MINUTES:
                        intervalMs = multiple * 60_000L;
                        break;
                    case HOURS:
                        intervalMs = multiple * 3_600_000L;
                        break;
                    case DAYS:
                        intervalMs = multiple * 86_400_000L;
                        break;
                    default:
                        throw new IllegalArgumentException("Unsupported unit: " + normalizationRule.getUnit());
                }

                long offsetMs = normalizationRule.getOffsetHours() * 3_600_000L;
                return ((timestamp - offsetMs) / intervalMs) * intervalMs + offsetMs;

            case FLOOR_CALENDAR:
                ZonedDateTime dt = Instant.ofEpochMilli(timestamp).atZone(ZoneOffset.UTC)
                        .minusHours(normalizationRule.getOffsetHours()); // rimuovo offset prima di calcolo
                switch (normalizationRule.getAlignTo()) {
                    case MONDAY:
                        dt = dt.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                                .truncatedTo(ChronoUnit.DAYS);
                        break;
                    case FIRST_DAY_OF_MONTH:
                        dt = dt.withDayOfMonth(1)
                                .truncatedTo(ChronoUnit.DAYS);
                        break;
                    default:
                        throw new IllegalArgumentException("Unsupported calendar align: " + normalizationRule.getAlignTo());
                }

                dt = dt.plusHours(normalizationRule.getOffsetHours()); // riapplico offset
                return dt.toInstant().toEpochMilli();

            case NOT_IMPLEMENTED:
                throw new UnsupportedOperationException("Normalization not implemented for interval: " + interval);

            default:
                throw new IllegalArgumentException("Unsupported normalization type: " + normalizationRule.getType());
        }
    }

}
