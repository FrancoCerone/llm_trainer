package com.cosmicdeflation.cryptogenerator.dto;

import com.cosmicdeflation.cryptogenerator.rest.deserialized.DecimalDeserializer;
import com.cosmicdeflation.cryptogenerator.rest.deserialized.DecimalSerializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.DecimalFormat;

@JsonSerialize(using = DecimalSerializer.class)
@JsonDeserialize(using = DecimalDeserializer.class)
public class Decimal implements Serializable, Comparable<Decimal> {

    public static final Decimal ZERO = new Decimal(BigDecimal.ZERO);
    private final BigDecimal bigDecimal;
    private static final int PRECISION = 8;

    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_EVEN;
    private static final MathContext MATH_CONTEXT = new MathContext(PRECISION, ROUNDING_MODE);


    public Decimal(char[] in, int offset, int len) {
        this.bigDecimal = new BigDecimal(in, offset, len, MathContext.UNLIMITED);
    }

    public Decimal(char[] in) {
        this.bigDecimal = new BigDecimal(in, 0, in.length, MathContext.UNLIMITED);
    }

    public Decimal(String val) {
        this.bigDecimal = new BigDecimal(val.toCharArray(), 0, val.length(), MathContext.UNLIMITED);
    }

    public Decimal(double val) {
        this.bigDecimal = new BigDecimal(Double.toString(val), MathContext.UNLIMITED);
    }

    public Decimal(BigInteger val) {
        this.bigDecimal = new BigDecimal(val, MathContext.UNLIMITED);
    }

    public Decimal(int val) {
        this.bigDecimal = new BigDecimal(val, MathContext.UNLIMITED);
    }

    public Decimal(long val) {
        this.bigDecimal = new BigDecimal(val, MathContext.UNLIMITED);
    }

    public Decimal(BigDecimal val) {
        this.bigDecimal = val;
    }

    public static Decimal valueOf(double val) {
        return new Decimal(val);
    }

    public static Decimal valueOf(BigDecimal val) {
        return new Decimal(val);
    }

    public static Decimal valueOf(String val) {
        return new Decimal(val);
    }

    public static Decimal valueOf(int val) {
        return new Decimal(val);
    }

    public int intValue() {
        return bigDecimal.intValue();
    }

    public long longValue() {
        return bigDecimal.longValue();
    }

    public float floatValue() {
        return bigDecimal.floatValue();
    }

    public double doubleValue() {
        return new BigDecimal(bigDecimal.doubleValue(), MATH_CONTEXT).doubleValue();
    }

    public byte byteValue() {
        return bigDecimal.byteValue();
    }


    public BigDecimal bigDecimalValue() {
        return bigDecimal;
    }

    public short shortValue() {
        return bigDecimal.shortValue();
    }

    public Decimal add(Decimal augend) {
        return new Decimal(bigDecimal.add(augend.getBigDecimal(), MATH_CONTEXT).doubleValue()).round();
    }

    public Decimal subtract(Decimal subtrahend) {
        return new Decimal(bigDecimal.subtract(subtrahend.getBigDecimal(), MATH_CONTEXT).doubleValue()).round();
    }

    public Decimal multiply(Decimal multiplicand) {
        return new Decimal(bigDecimal.multiply(multiplicand.getBigDecimal(), MathContext.UNLIMITED));
    }

    public Decimal divide(Decimal divisor) {
        return new Decimal(bigDecimal.divide(divisor.getBigDecimal(), MATH_CONTEXT).doubleValue()).round();
    }

    public Decimal divideToIntegralValue(Decimal divisor) {
        return new Decimal(bigDecimal.divideToIntegralValue(divisor.getBigDecimal(), MathContext.UNLIMITED));
        //return new Decimal(bigDecimal.divideToIntegralValue(divisor.getBigDecimal(), MATH_CONTEXT).doubleValue()).round();
    }

    public Decimal remainder(Decimal divisor) {
        return new Decimal(bigDecimal.remainder(divisor.getBigDecimal(), MathContext.UNLIMITED));
    }

    public Decimal[] divideAndRemainder(Decimal divisor) {
        //BigDecimal[] bigDecimals = bigDecimal.divideAndRemainder(divisor.getBigDecimal(), MATH_CONTEXT);
        BigDecimal[] bigDecimals = bigDecimal.divideAndRemainder(divisor.getBigDecimal(), MathContext.UNLIMITED);
        Decimal[] divideAndRemainders = new Decimal[bigDecimals.length];
        for (int i = 0; i < bigDecimals.length; i++) {
            //divideAndRemainders[i] = new Decimal(bigDecimals[i].doubleValue()).round();
            divideAndRemainders[i] = new Decimal(bigDecimals[i]);
        }
        return divideAndRemainders;
    }

    public Decimal sqrt() {
        return new Decimal(bigDecimal.sqrt(MathContext.UNLIMITED));
        //return new Decimal(bigDecimal.sqrt(MATH_CONTEXT).doubleValue()).round();
    }

    public Decimal pow(int n) {
        return new Decimal(bigDecimal.pow(n, MATH_CONTEXT).doubleValue()).round();
    }

    public Decimal abs() {
        return new Decimal(bigDecimal.abs(MATH_CONTEXT).doubleValue()).round();
    }

    public Decimal negate() {
        return new Decimal(bigDecimal.negate(MATH_CONTEXT).doubleValue()).round();
    }

    public Decimal plus() {
        return new Decimal(bigDecimal.plus(MATH_CONTEXT).doubleValue()).round();
    }

    public int signum() {
        return bigDecimal.signum();
    }

    public int scale() {
        return bigDecimal.scale();
    }

    public int precision() {
        return bigDecimal.precision();
    }

    public BigInteger unscaledValue() {
        return bigDecimal.unscaledValue();
    }

    public Decimal round() {
        return new Decimal(bigDecimal
                .setScale(PRECISION, ROUNDING_MODE)
                .round(MATH_CONTEXT)
                .doubleValue()
        );
    }

    public int compareTo(Decimal val) {
        return bigDecimal.compareTo(val.getBigDecimal());
    }

    public boolean equalTo(Decimal decimal) {
        return bigDecimal.compareTo(decimal.getBigDecimal()) == 0;
    }

    public boolean equalTo(Double doubleValue) {
        return bigDecimal.compareTo(Decimal.valueOf(doubleValue).getBigDecimal()) == 0;
    }

    public boolean greaterOrEqualTo(Decimal decimal) {
        return bigDecimal.compareTo(decimal.getBigDecimal()) >= 0;
    }

    public boolean greaterOrEqualTo(Double doubleValue) {
        return bigDecimal.compareTo(Decimal.valueOf(doubleValue).bigDecimal) >= 0;
    }

    public boolean lessOrEqualTo(Decimal decimal) {
        return bigDecimal.compareTo(decimal.getBigDecimal()) <= 0;
    }

    public boolean lessOrEqualTo(Double doubleValue) {
        return bigDecimal.compareTo(Decimal.valueOf(doubleValue).getBigDecimal()) <= 0;
    }

    public boolean greaterThan(Decimal decimal) {
        return bigDecimal.compareTo(decimal.getBigDecimal()) > 0;
    }

    public boolean greaterThan(Double doubleValue) {
        return bigDecimal.compareTo(Decimal.valueOf(doubleValue).getBigDecimal()) > 0;
    }

    public boolean lessThan(Decimal decimal) {
        return bigDecimal.compareTo(decimal.getBigDecimal()) < 0;
    }

    public boolean lessThan(Double doubleValue) {
        return bigDecimal.compareTo(Decimal.valueOf(doubleValue).getBigDecimal()) < 0;
    }

    public boolean equals(Object obj) {
        if (!(obj instanceof Decimal)) {
            return false;
        } else {
            return compareToDecimal((Decimal) obj);
        }
    }

    public boolean compareToDecimal(Decimal x) {
        return bigDecimal.compareTo(x.getBigDecimal()) == 0;
    }

    public Decimal min(Decimal val) {
        return new Decimal(bigDecimal.min(val.getBigDecimal()).doubleValue());
    }

    public Decimal max(Decimal val) {
        return new Decimal(bigDecimal.max(val.getBigDecimal()).doubleValue());
    }

    public int hashCode() {
        return bigDecimal.hashCode();
    }

    public String toString() {
        BigDecimal scaledBigDecimal = bigDecimal.setScale(PRECISION, ROUNDING_MODE);
        return scaledBigDecimal.toPlainString(); // we need of toPlainString to avoid the SCIENTIFIC NOTATION (like 1E-8)
    }

    public String toEngineeringString() {
        return bigDecimal.toEngineeringString();
    }

    public String toPlainString() {
        return bigDecimal.toPlainString();
    }

    public BigInteger toBigInteger() {
        return bigDecimal.toBigInteger();
    }

    public BigInteger toBigIntegerExact() {
        return bigDecimal.toBigIntegerExact();
    }

    public long longValueExact() {
        return bigDecimal.longValueExact();
    }

    public int intValueExact() {
        return bigDecimal.intValueExact();
    }

    public short shortValueExact() {
        return bigDecimal.shortValueExact();
    }

    public byte byteValueExact() {
        return bigDecimal.byteValueExact();
    }

    public Decimal ulp() {
        return new Decimal(bigDecimal.ulp().doubleValue());
    }

    public String format() {
        DecimalFormat decimalFormat = new DecimalFormat("#####0.00000000");
        return decimalFormat.format(bigDecimal);
    }

    private BigDecimal getBigDecimal() {
        return bigDecimal;
    }
}
