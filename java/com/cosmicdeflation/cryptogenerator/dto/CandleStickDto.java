package com.cosmicdeflation.cryptogenerator.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Objects;
import java.util.function.Predicate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class CandleStickDto {
    private Integer id;
    private String interval;
    private Date openTime;
    private boolean isTemporary;
    private Decimal open;
    private Decimal high;
    private Decimal low;
    private Decimal close;
    private Decimal volume;
    private Date closeTime;
    private Long numberOfTrades;
    private Decimal takerBuyBaseAssetVolume;
    private Decimal takerBuyQuoteAssetVolume;
    private String baseAsset;
    private String quoteAsset;
    private Exchange exchange;
    private Market market;

    public static Predicate<CandleStickDto> intervalIs(String interval) {
        return candleStick -> candleStick.getInterval().equals(interval);
    }

    public static Predicate<CandleStickDto> openTimeIsAfter(Date date) {
        return candleStick -> candleStick.getOpenTime().compareTo(date) > 0;
    }

    public static Predicate<CandleStickDto> openTimeIs(Date date) {
        return candleStick -> candleStick.getOpenTime().compareTo(date) == 0;
    }

    public static Predicate<CandleStickDto> closeTimeIsBefore(Date date) {
        return candleStick -> candleStick.getCloseTime().compareTo(date) < 0;
    }

    public static Predicate<CandleStickDto> closeTimeIs(Date date) {
        return candleStick -> candleStick.getCloseTime().compareTo(date) == 0;
    }

    public static Predicate<CandleStickDto> baseAssetIs(String baseAsset) {
        return candleStick -> candleStick.getBaseAsset().equals(baseAsset);
    }

    public static Predicate<CandleStickDto> quoteAssetIs(String quoteAsset) {
        return candleStick -> candleStick.getQuoteAsset().equals(quoteAsset);
    }

    public static Predicate<CandleStickDto> exchangeIs(Exchange exchange) {
        return candleStick -> candleStick.getExchange() == exchange;
    }

    public static Predicate<CandleStickDto> marketIs(Market market) {
        return candleStick -> candleStick.getMarket() == market;
    }


    public static Predicate<CandleStickDto> highIs(Decimal high) {
        //return candleStick -> candleStick.getHigh().compareToDecimal(high);
        return candleStick -> Objects.equals(candleStick.getHigh(), high);
    }

    public static Predicate<CandleStickDto> openIs(Decimal open) {
        //return candleStick -> candleStick.getOpen().compareToDecimal(open);
        return candleStick -> Objects.equals(candleStick.getOpen(), open);
    }

    public static Predicate<CandleStickDto> closeIs(Decimal close) {
        //return candleStick -> candleStick.getClose().compareToDecimal(close);
        return candleStick -> Objects.equals(candleStick.getClose(), close);
    }

    public static Predicate<CandleStickDto> isMissing() {
        return closeIs(null);
    }
}
