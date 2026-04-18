package com.cosmicdeflation.cryptogenerator.strategy.param;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

@Component
public class ParameterExtractor {


    public <T> Optional<T> extractParam(Map<String, Object> params, AbstractGenericParam<T> param)
            throws ParameterExtractorException {
        Object paramValue = params.get(param.getName());
        Class<T> type = param.getParameterClass();
        // 1. Caso valore null
        if (paramValue == null) {
            // Se il parametro è nullable, restituisco un Optional vuoto
            if (param.isNullable()) {
                return Optional.empty();
            } else {
                // Altrimenti, errore
                throw new ParameterExtractorException(
                        String.format("Parametro '%s' mancante (atteso tipo: %s).",
                                param.getName(),
                                type.getSimpleName()));
            }
        }
        // 2. Se il tipo atteso è un Enum
        if (Enum.class.isAssignableFrom(type)) {
            // Se è già un Enum, effettuo il cast diretto
            if (paramValue instanceof Enum) {
                return Optional.of(exctractEnumValueFromEnum(param, type.cast(paramValue)));
            }
            // Se è una stringa, provo a convertirla in Enum
            else if (paramValue instanceof String) {
                @SuppressWarnings("unchecked")
                Class<Enum> enumType = (Class<Enum>) type;
                return Optional.of(extractEnumValueFromString(param, (String) paramValue, enumType));
            }
            // In tutti gli altri casi, sollevo un errore
            else {
                throw invalidParameterException(param, paramValue);
            }
        }
        // 3. Se il tipo atteso è Decimal e il valore è Double
        if (Decimal.class.isAssignableFrom(type) && paramValue instanceof Double) {
            // Effettua la conversione Double -> Decimal
            return Optional.of(type.cast(new Decimal((Double) paramValue)));
        }
        // 3. Se il tipo atteso è Decimal e il valore è Double
        if (Decimal.class.isAssignableFrom(type) && paramValue instanceof Integer) {
            // Effettua la conversione Double -> Decimal
            return Optional.of(type.cast(new Decimal((Integer) paramValue)));
        }
        // 4. Se il valore è direttamente compatibile con il tipo T (es. String, Integer, ecc.)
        if (type.isInstance(paramValue)) {
            return Optional.of(type.cast(paramValue));
        }
        // 5. Se nessuno dei casi sopra è soddisfatto, l'input non è valido
        throw invalidParameterException(param, paramValue);
    }

    /**
     * Metodo di utilità per costruire eccezioni con un messaggio chiaro e coerente.
     */
    private ParameterExtractorException invalidParameterException(AbstractGenericParam<?> param, Object paramValue) {
        return new ParameterExtractorException(
                String.format(
                        "Parametro '%s' non valido. Valore: '%s' (tipo: %s), atteso: %s%s.",
                        param.getName(),
                        paramValue,
                        paramValue.getClass().getSimpleName(),
                        param.getParameterClass().getSimpleName(),
                        param.isNullable() ? " o null" : ""
                )
        );
    }


    private <T> T extractEnumValueFromString(AbstractGenericParam param, String paramValue, Class<Enum> type) {
        try {
            T enumValue = (T) Enum.valueOf(type, paramValue);
            return enumValue;
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid enum value for parameter: " + param.getName(), e);
        }
    }


    private <T> T exctractEnumValueFromEnum(AbstractGenericParam param, T paramValue) {
        try {
            return paramValue;
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid enum value for parameter: " + param.getName(), e);
        }
    }


}
