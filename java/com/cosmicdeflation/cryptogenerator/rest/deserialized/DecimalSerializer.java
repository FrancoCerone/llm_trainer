package com.cosmicdeflation.cryptogenerator.rest.deserialized;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;


public class DecimalSerializer extends JsonSerializer<Decimal> {
    @Override
    public void serialize(Decimal decimal, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        jsonGenerator.writeNumber(decimal.toString());
    }
}
