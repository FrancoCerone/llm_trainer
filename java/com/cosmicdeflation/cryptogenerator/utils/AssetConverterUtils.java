package com.cosmicdeflation.cryptogenerator.utils;

import com.cosmicdeflation.cryptogenerator.dto.CandleStickDto;
import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.OrderDto;
import com.cosmicdeflation.cryptogenerator.exception.AssetConverterException;
import lombok.extern.log4j.Log4j2;

import java.util.*;
import java.util.stream.Collectors;

import static com.cosmicdeflation.cryptogenerator.dto.CandleStickDto.openTimeIs;

@Log4j2
public class AssetConverterUtils {

    private AssetConverterUtils() {
    }

    public static Decimal convert(List<OrderDto> orders, List<CandleStickDto> candleSticks, Date date, Decimal amount, String sourceAsset, String targetAsset) throws AssetConverterException {

        // No conversion needed if the assets are the same
        if (sourceAsset.equals(targetAsset)) {
            return amount;
        }

        // Find the candlestick that matches the sourceAsset pair (in either direction)
        CandleStickDto candleStick = candleSticks.stream()
                .filter(c -> openTimeIs(date).test(c) &&
                        ((sourceAsset.equals(c.getBaseAsset()) && targetAsset.equals(c.getQuoteAsset())) ||
                                (targetAsset.equals(c.getBaseAsset()) && sourceAsset.equals(c.getQuoteAsset()))))
                .findFirst()
                .orElseThrow(() -> new AssetConverterException(
                        "Cannot find candlestick with open time " +
                                DateUtils.convertDateToString(date) +
                                " BaseAsset or QuoteAsset does not match: " + targetAsset));

        List<OrderDto> ordersAtSameTime = Optional.ofNullable(orders)
                .orElseGet(Collections::emptyList)
                .stream()
                .filter(o -> isSameTimeOfCandlesticks(o, candleStick))
                .toList();
        Decimal close = candleStick.getClose();
        if (!ordersAtSameTime.isEmpty()) {
            if (ordersAtSameTime.size() > 1) {
                if (!areSameKindOfCandleStick(ordersAtSameTime, candleStick)) {
                    String candlestickInfo = String.format(
                            "[exchange=%s, market=%s, pair=%s/%s, openTime=%s]",
                            candleStick.getExchange(),
                            candleStick.getMarket(),
                            candleStick.getBaseAsset(),
                            candleStick.getQuoteAsset(),
                            DateUtils.convertDateToString(candleStick.getOpenTime())
                    );

                    String ordersInfo = ordersAtSameTime.stream()
                            .map(o -> String.format(
                                    "[exchange=%s, market=%s, pair=%s/%s, price=%s]",
                                    o.getExchange(),
                                    o.getMarket(),
                                    o.getBaseAsset(),
                                    o.getQuoteAsset(),
                                    o.getPrice()
                            ))
                            .distinct()
                            .collect(Collectors.joining(", "));

                    String errorMessage = "Inconsistent orders detected for the same candlestick. " +
                            "Candlestick: " + candlestickInfo + ". " +
                            "Found orders: " + ordersInfo + ". " +
                            "All orders must belong to the same exchange, market, and asset pair. " +
                            "Multi-exchange, multi-market, and multi-asset strategies are not supported yet.";
                    log.error(errorMessage);
                    throw new AssetConverterException(
                            errorMessage
                    );
                }
            }
            var orderAssetPrice = ordersAtSameTime.get(0).getPrice();
            close = orderAssetPrice != null ? orderAssetPrice : close;

        }
        if (close == null) {
            throw new AssetConverterException("Close price is null for candlestick " +
                    candleStick.getBaseAsset() + "/" + candleStick.getQuoteAsset() +
                    " at date " + DateUtils.convertDateToString(date));
        }

        // Conversion logic based on pair orientation
        if (candleStick.getBaseAsset().equals(sourceAsset) && candleStick.getQuoteAsset().equals(targetAsset)) {
            // Direct pair: sourceAsset -> targetAsset (e.g., BTC -> USDT)
            return amount.multiply(close);
        } else if (candleStick.getBaseAsset().equals(targetAsset) && candleStick.getQuoteAsset().equals(sourceAsset)) {
            // Inverted pair: sourceAsset -> targetAsset (e.g., USDT -> BTC)
            return amount.divide(close);
        }

        // If this point is reached, the data is inconsistent
        throw new AssetConverterException("Conversion logic mismatch between " + sourceAsset + " and " + targetAsset +
                ". Found candlestick: " + candleStick.getBaseAsset() + "/" + candleStick.getQuoteAsset());
    }

    private static boolean areSameKindOfCandleStick(List<OrderDto> orders,
                                                    CandleStickDto candleStick) {

        if (orders == null || orders.isEmpty() || candleStick == null) {
            return false;
        }

        return orders.stream().allMatch(order ->
                Objects.equals(order.getMarket().name(), candleStick.getMarket().name()) &&
                        Objects.equals(order.getExchange().name(), candleStick.getExchange().name()) &&
                        Objects.equals(order.getBaseAsset(), candleStick.getBaseAsset()) &&
                        Objects.equals(order.getQuoteAsset(), candleStick.getQuoteAsset())
        );
    }

    private static boolean isSameTimeOfCandlesticks(OrderDto o, CandleStickDto candleStick) {
        Date orderTime = o.getTimeOfCreation();
        Date openTime = candleStick.getOpenTime();
        Date closeTime = candleStick.getCloseTime();

        return orderTime.equals(openTime) ||
                (orderTime.after(openTime) && orderTime.before(closeTime));
    }

}
