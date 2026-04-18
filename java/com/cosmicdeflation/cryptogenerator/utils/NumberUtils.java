package com.cosmicdeflation.cryptogenerator.utils;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;

import java.math.BigDecimal;
import java.text.DecimalFormat;

public class NumberUtils {

    private static final String DECIMAL_FORMAT_PATTERN = "#.########";

    public static String format(Double number) {
        DecimalFormat decimalFormat = new DecimalFormat(NumberUtils.DECIMAL_FORMAT_PATTERN);
        return decimalFormat.format(number);
    }

    public static String format(BigDecimal number) {
        DecimalFormat decimalFormat = new DecimalFormat(NumberUtils.DECIMAL_FORMAT_PATTERN);
        return decimalFormat.format(number);
    }

    public static String format(Decimal number) {
        DecimalFormat decimalFormat = new DecimalFormat(NumberUtils.DECIMAL_FORMAT_PATTERN);
        return decimalFormat.format(number.bigDecimalValue());
    }

}
