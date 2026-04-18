package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.dto.CandleStickDto;
import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.utils.HuobiConverterUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import static com.cosmicdeflation.cryptogenerator.dto.Market.USDT_M;

@Log4j2
@Service
public class QuantityCalculationService {

    /**
     * Calculates the correct base asset quantity from quote asset amount
     * based on the current price, exchange, and market type.
     *
     * @param tradingStrategy The trading strategy containing exchange, market, and quote asset amount
     * @param currentPrice    The current price of the asset (close price from candlestick)
     * @return The quantity in base asset
     */
    public Decimal calculateBaseAssetQuantity(TradingStrategy tradingStrategy, Decimal currentPrice) {
        Exchange exchange = Exchange.valueOf(tradingStrategy.getExchange());
        Market market = Market.valueOf(tradingStrategy.getMarket());
        Decimal quoteAssetAmount = tradingStrategy.getQuoteAssetAmount();

        log.debug("Calculating base asset quantity for exchange: {}, market: {}, quoteAssetAmount: {}, currentPrice: {}",
                exchange, market, quoteAssetAmount, currentPrice);

        return switch (exchange) {
            case BINANCE -> calculateBinanceQuantity(market, quoteAssetAmount, currentPrice);
            case HUOBI -> calculateHuobiQuantity(market, quoteAssetAmount, currentPrice);
        };
    }

    /**
     * Calculates quantity for Binance exchange.
     */
    private Decimal calculateBinanceQuantity(Market market, Decimal quoteAssetAmount, Decimal currentPrice) {
        if (market == Market.SPOT) {
            // For SPOT market: quantity = quoteAssetAmount / currentPrice
            return quoteAssetAmount.divide(currentPrice);
        }
        throw new IllegalArgumentException("Unsupported market type: " + market);
    }

    /**
     * Calculates quantity for Huobi exchange.
     */
    private Decimal calculateHuobiQuantity(Market market, Decimal quoteAssetAmount, Decimal currentPrice) {
        if (market == USDT_M) {
            // For USDT-M futures: use Huobi specific contract calculation
            return HuobiConverterUtils.convertUsdtAmountToBaseAmoutnQuantity(quoteAssetAmount, currentPrice);

        }
        throw new IllegalArgumentException("Unsupported market type: " + market);
    }

    /**
     * Alternative method that uses CandleStickDto directly.
     */
    public Decimal calculateBaseAssetQuantity(TradingStrategy tradingStrategy, CandleStickDto candleStick) {
        return calculateBaseAssetQuantity(tradingStrategy, candleStick.getClose());
    }
}
