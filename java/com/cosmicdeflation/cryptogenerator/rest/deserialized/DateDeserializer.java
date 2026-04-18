package com.cosmicdeflation.cryptogenerator.rest.deserialized;

import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import lombok.extern.log4j.Log4j2;

import java.io.IOException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Date;

@Log4j2
public class DateDeserializer extends JsonDeserializer<Date> {


    @Override
    public Date deserialize(JsonParser p, DeserializationContext ctxt) {
        String dateStr = null;

        try {
            dateStr = p.getText();
        } catch (IOException e) {
            // Problem reading the raw string from JSON
            log.error("Failed to read date string from JSON payload", e);
            throw new RuntimeException("Unable to read date value from JSON: " + e.getMessage(), e);
        }

        return parseFromString(dateStr);
    }

    public static Date parseFromString(String dateStr) {

        // First attempt: custom format
        try {
            return DateUtils.convertStringToDate(dateStr);
        } catch (Exception e) {
            log.debug("Parsing failed with custom format for '{}'. Trying ISO 8601 format.", dateStr);
        }

        // Second attempt: ISO 8601 format
        try {
            Instant instant = Instant.parse(dateStr);
            return Date.from(instant);
        } catch (DateTimeParseException e) {
            log.error("Failed to parse date '{}'. Supported formats: 'yyyy-MM-dd HH:mm:ss Z' or ISO 8601 (e.g. 2025-07-01T14:07:25.000Z).", dateStr, e);
            throw new RuntimeException("Invalid date format: '" + dateStr +
                    "'. Expected formats: 'yyyy-MM-dd HH:mm:ss Z' or ISO 8601 (e.g. 2025-07-01T14:07:25.000Z)", e);
        }
    }
}
