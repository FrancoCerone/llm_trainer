package com.cosmicdeflation.cryptogenerator.entity.converter;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.module.SimpleModule;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.log4j.Log4j2;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Log4j2
@Converter
public class JsonMapConverter implements AttributeConverter<Map<String, Object>, String> {

    private static final ObjectMapper objectMapper = createMapper();

    private static ObjectMapper createMapper() {
        ObjectMapper mapper = new ObjectMapper();
        // Usa BigDecimal invece di Double
        mapper.enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
        // Evita notazione scientifica
        mapper.enable(SerializationFeature.WRITE_BIGDECIMAL_AS_PLAIN);

        // Supporto custom Decimal
        SimpleModule module = new SimpleModule();
        module.addSerializer(Decimal.class, new JsonSerializer<Decimal>() {
            @Override
            public void serialize(Decimal value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
                gen.writeString(value.toPlainString());
            }
        });

        module.addDeserializer(Decimal.class, new JsonDeserializer<Decimal>() {
            @Override
            public Decimal deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                return Decimal.valueOf(p.getValueAsString());
            }
        });

        mapper.registerModule(module);

        return mapper;
    }


    @Override
    public String convertToDatabaseColumn(Map<String, Object> attribute) {
        if (attribute == null || attribute.isEmpty()) {
            return null;
        }

        try {
            Map<String, Object> normalized = normalizeMap(attribute);
            return objectMapper.writeValueAsString(normalized);
        } catch (JsonProcessingException e) {
            log.error("Error while converting parameterMap to JSON string. Value: {}", attribute, e);
            return null;
        }
    }

    @Override
    public Map<String, Object> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return new HashMap<>();
        }

        try {
            Map<String, Object> raw = objectMapper.readValue(dbData, new TypeReference<>() {
            });
            return convertBigDecimalsToDecimal(raw);
        } catch (IOException e) {
            log.error("Error while converting JSON string to Map. Value: {}", dbData, e);
            return Collections.emptyMap();
        }
    }

    private Map<String, Object> normalizeMap(Map<String, Object> original) {
        Map<String, Object> normalized = new HashMap<>();

        for (Map.Entry<String, Object> entry : original.entrySet()) {
            Object value = entry.getValue();

            if (value instanceof BigDecimal bd) {
                // Se zero → 0
                if (bd.compareTo(BigDecimal.ZERO) == 0) {
                    normalized.put(entry.getKey(), BigDecimal.ZERO);
                } else {
                    normalized.put(entry.getKey(), bd.stripTrailingZeros());
                }
            } else {
                normalized.put(entry.getKey(), value);
            }
        }

        return normalized;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> convertBigDecimalsToDecimal(Map<String, Object> map) {
        Map<String, Object> converted = new HashMap<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            converted.put(entry.getKey(), convertValue(entry.getValue()));
        }
        return converted;
    }

    @SuppressWarnings("unchecked")
    private Object convertValue(Object value) {
        if (value instanceof BigDecimal bd) {
            return Decimal.valueOf(bd);
        }
        if (value instanceof Map<?, ?> nestedMap) {
            return convertBigDecimalsToDecimal((Map<String, Object>) nestedMap);
        }
        if (value instanceof List<?> nestedList) {
            List<Object> convertedList = new ArrayList<>(nestedList.size());
            for (Object item : nestedList) {
                convertedList.add(convertValue(item));
            }
            return convertedList;
        }
        return value;
    }
}
