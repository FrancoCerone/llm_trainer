package com.cosmicdeflation.cryptogenerator.rest.deserialized;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;


public class DecimalDeserializer extends JsonDeserializer<Decimal> {

    private final Logger log = LoggerFactory.getLogger(DateDeserializer.class);

    @Override
    public Decimal deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) {
        try {
            return jsonParser.getText() != null ? new Decimal(jsonParser.getText()) : null;
        } catch (IOException e) {
            e.printStackTrace();
            log.error(e.getMessage(), e);
            throw new RuntimeException(e.getMessage());
        }
    }
}
