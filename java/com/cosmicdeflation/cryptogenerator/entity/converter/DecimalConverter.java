package com.cosmicdeflation.cryptogenerator.entity.converter;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import static java.util.Objects.nonNull;

@Converter
public class DecimalConverter implements AttributeConverter<Decimal, Double> {
    @Override
    public Double convertToDatabaseColumn(Decimal decimal) {

        return nonNull(decimal) ? decimal.doubleValue() : null;
    }

    @Override
    public Decimal convertToEntityAttribute(Double aDouble) {
        return nonNull(aDouble) ? Decimal.valueOf(aDouble) : null;
    }
}
