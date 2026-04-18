package com.cosmicdeflation.cryptogenerator.utils;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class DateUtils {

    public static final String UTC_ZONE = "UTC";
    private static final ZoneOffset UTC = ZoneOffset.UTC;

    public static final String datePattern = "yyyy-MM-dd HH:mm:ss Z";

    public static Date convertToUtcDate(Long time) {

        Instant instant = Instant.ofEpochMilli(time);
        // date.from crate a date with local Time
        Date date = Date.from(instant);
        // we have to convert in UTC
        // because we want use only UTC time
        return getUtcDate(date);
    }

    private static Date getUtcDate(Date date) {
        DateFormat formatterUTC = new SimpleDateFormat(datePattern);
        formatterUTC.setTimeZone(getTimeZone());

        try {
            return new SimpleDateFormat(datePattern).parse(formatterUTC.format(date));
        } catch (ParseException e) {
            // the exception can't be generated because the dataPattern is OK!!
            throw new RuntimeException(e.getMessage());
        }
    }

    public static int divideByThousand(Long number) {
        if (number == null) {
            throw new IllegalArgumentException("Number must not be null");
        }
        return (int) (number / 1000L);
    }


    public static Long convertToTimeLong(Date date) {
        return date.getTime();
    }

    public static Date convertStringToDate(String stringDate) {
        return convertStringToDate(stringDate, DateUtils.datePattern);
    }

    private static Date convertStringToDate(String stringDate, String datePattern) {
        try {
            SimpleDateFormat formatter = new SimpleDateFormat(datePattern);
            formatter.setTimeZone(getTimeZone());
            return formatter.parse(stringDate);
        } catch (ParseException e) {
            // the exception can't be generated because the dataPattern is OK!!
            throw new RuntimeException(e.getMessage());
        }
    }

    public static String convertDateToString(Date date) {
        DateFormat dateFormat = new SimpleDateFormat(datePattern);
        return dateFormat.format(date);
    }

    public static TimeZone getTimeZone() {
        TimeZone tz = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone(UTC_ZONE));
        return tz;
    }

    public static Date getUtcNow() {
        OffsetDateTime now = OffsetDateTime.now(UTC);
        OffsetDateTime atOffset = now.toInstant().atOffset(UTC);
        long epochMilli = atOffset.toInstant().toEpochMilli();
        return convertToUtcDate(epochMilli);
    }

    public static Date addDays(Date date, int days) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE, days);
        return cal.getTime();
    }

    public static Date addYears(Date date, int years) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.YEAR, years);
        return cal.getTime();
    }

    public static Date addSeconds(Date date, long milliseconds) {
        int seconds = Math.round(milliseconds / 1000);
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.SECOND, seconds);
        return cal.getTime();
    }

    public static Date addHours(Date date, int hours) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.HOUR_OF_DAY, hours);
        return cal.getTime();
    }

    public static Date convertFromCustomFormat(String inputDate, DateTimeFormatter inputFormatter) {

        // Parsing della stringa di input al tipo ZonedDateTime usando il formatter passato
        ZonedDateTime zonedDateTime = ZonedDateTime.parse(inputDate, inputFormatter);

        // Converte ZonedDateTime a un oggetto Date
        return Date.from(zonedDateTime.toInstant());
    }

}
