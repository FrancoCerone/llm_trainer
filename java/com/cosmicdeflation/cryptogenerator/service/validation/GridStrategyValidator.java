package com.cosmicdeflation.cryptogenerator.service.validation;

import com.cosmicdeflation.cryptogenerator.configuration.GridValidationProperties;
import com.cosmicdeflation.cryptogenerator.dto.CandleStickDto;
import com.cosmicdeflation.cryptogenerator.dto.CreateStrategyRequest;
import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.GridDto;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.dto.NormalizationRule;
import com.cosmicdeflation.cryptogenerator.dto.StrategyType;
import com.cosmicdeflation.cryptogenerator.dto.ExchangeInfo;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exception.BadRequestException;
import com.cosmicdeflation.cryptogenerator.exception.InternalServerError;
import com.cosmicdeflation.cryptogenerator.service.AssetServiceCacheDecorator;
import com.cosmicdeflation.cryptogenerator.service.CandleStickService;
import com.cosmicdeflation.cryptogenerator.service.GridService;
import com.cosmicdeflation.cryptogenerator.service.impl.StrategyValidationException;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractorException;
import com.cosmicdeflation.cryptogenerator.utils.IntervalUtils;
import com.cosmicdeflation.cryptogenerator.utils.RealTimeUtil;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

/**
 * Validator for Grid strategy that validates order quantity against minLotSize.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GridStrategyValidator implements StrategyTypeValidator {

    public static final String MISSING_GRID_PARAMS_ERROR = "MISSING_GRID_PARAMS";

    private final AssetServiceCacheDecorator assertServiceCacheDecorator;
    private final GridService gridService;
    private final CandleStickService candleStickService;
    private final GridValidationProperties gridValidationProperties;
    private final RealTimeUtil realTimeUtil;

    @Override
    public StrategyType getSupportedType() {
        return StrategyType.GRID;
    }

    @Override
    public void validate(CreateStrategyRequest request) throws StrategyValidationException {
        validateMinLotSize(request);
    }


    /*
     * È il minimo quantitativo di un asset che può essere negoziato su una specifica coppia di trading.
     * Ad esempio, se il minLotSize per BTC/USD è 0.001 BTC, non puoi piazzare un ordine per 0.0005 BTC.
     *
     * Quindi per fare questo controllo dobbiamo sapere in anticipo la quantità di ogni singolo ordine.
     * La grid strategy effettua un ordine a mercato iniziale per equilibrare base e quote asset.
     * Successivamente divide la quantità di base asset in N ordini di vendita
     * tanti quanti sono le griglie al di sopra del prezzo corrente della coppia di trading,
     * e divide la quantità di quote asset in K ordini di acquisto tanti quanti sono le griglie al di sotto del prezzo corrente.
     *
     * Quindi ho bisogno di applicare la validazione del minLotSize a:
     * - ordine iniziale a mercato
     * - ogni ordine di acquisto o vendita a limite generato dalla griglia tenendo in conto la tipologia di grid, aritmetica o geometrica.
     */

    private void validateMinLotSize(CreateStrategyRequest request) throws StrategyValidationException {
        // Get symbol rules from asset service
        ExchangeInfo exchangeInfo = getExchangeInfo(request);
        if (isNull(exchangeInfo) || isNull(exchangeInfo.getMinLotSize())) {
            String errorMessage = String.format("Could not retrieve symbol rules for %s%s", request.getBaseAsset(), request.getQuoteAsset());
            throw new InternalServerError(errorMessage);
        }

        Decimal minLotSize = exchangeInfo.getMinLotSize();

        // Calculate the quantity per order (gridWidth)
        Decimal orderQuantity = calculateOrderQuantity(request);
        if (orderQuantity == null) {
            log.warn("Could not calculate order quantity for Grid strategy validation");
            return;
        }

        // Validate that order quantity is not less than minLotSize
        if (orderQuantity.lessThan(minLotSize)) {
            String errorMessage = String.format(
                    "Order quantity %s is less than minimum lot size %s for symbol %s%s. " +
                    "Consider reducing the number of grids or increasing the total amount.",
                    orderQuantity.format(),
                    minLotSize.format(),
                    request.getBaseAsset(),
                    request.getQuoteAsset()
            );
            log.error(errorMessage);
            throw new StrategyValidationException(errorMessage);
        }

        log.debug("Grid strategy validation passed: order quantity {} >= minLotSize {}",
                orderQuantity.format(), minLotSize.format());
    }

    private ExchangeInfo getExchangeInfo(CreateStrategyRequest request) throws StrategyValidationException {
        String baseAsset = request.getBaseAsset();
        String quoteAsset = request.getQuoteAsset();
        String exchange = nonNull(request.getExchange()) ? request.getExchange().name() : null;
        String market = nonNull(request.getMarket()) ? request.getMarket().name() : null;
        try {
            return assertServiceCacheDecorator.getExchangeInfo(baseAsset, quoteAsset, exchange, market);
        } catch (FeignException e) {
            String errorMessage = String.format("Unable to retrieve symbol rules for %s%s on %s %s: %s", baseAsset, quoteAsset, exchange, market, e.getMessage());
            log.error(errorMessage, e);
            throw new StrategyValidationException(errorMessage, e);
        }
    }

    /**
     * Calculates the order quantity (gridWidth) for the Grid strategy using current price with safety margin.
     * Formula: totalBaseAmount / numberOfGrids
     * where totalBaseAmount = baseAssetAmount + (quoteAssetAmount / worstCasePrice)
     *
     * The worst-case price is calculated as: currentPrice * (1 + marginPercentage/100)
     * This accounts for potential price increases that would reduce the effective gridWidth.
     */
    private Decimal calculateOrderQuantity(CreateStrategyRequest request) throws StrategyValidationException {
        List<GridDto> grids = generateGrids(request);

        // Get base and quote amounts
        Decimal baseAssetAmount = request.getBaseAssetAmount();
        Decimal quoteAssetAmount = request.getQuoteAssetAmount();

        // We need at least one of the amounts to calculate
        if (isNullOrZero(baseAssetAmount) && isNullOrZero(quoteAssetAmount)) {
            throw new StrategyValidationException("At least one of baseAssetAmount or quoteAssetAmount must be provided");
        }

        int numberOfGrids = grids.size();

        // Case 1: Only baseAssetAmount provided - no price dependency
        if (!isNullOrZero(baseAssetAmount) && isNullOrZero(quoteAssetAmount)) {
            return baseAssetAmount.divide(Decimal.valueOf(numberOfGrids));
        }

        // Case 2 & 3: quoteAssetAmount provided (with or without baseAssetAmount)
        // We need the current price to calculate the worst-case gridWidth
        //@TODO probably it needs to be improved in case of a backtest.
        // The current price to be retrieved is the one at the moment of the order execution
        // not the one at the moment of the strategy creation.
        Decimal currentPrice = getCurrentPrice(request);
        if (currentPrice == null) {
            log.warn("Could not retrieve current price for {}{}. MinLotSize validation will be performed at runtime.",
                    request.getBaseAsset(), request.getQuoteAsset());
            // Fallback: if we have baseAssetAmount, validate with that only
            if (!isNullOrZero(baseAssetAmount)) {
                return baseAssetAmount.divide(Decimal.valueOf(numberOfGrids));
            }
            return null;
        }

        // Calculate worst-case price (price goes UP -> less base equivalent for quote -> smaller gridWidth)
        Decimal worstCasePrice = calculateWorstCasePrice(currentPrice);

        // Calculate totalBaseAmount with worst-case scenario
        Decimal baseEquivalentQuoteAmount = quoteAssetAmount.divide(worstCasePrice);
        Decimal totalBaseAmount = isNullOrZero(baseAssetAmount)
                ? baseEquivalentQuoteAmount
                : baseAssetAmount.add(baseEquivalentQuoteAmount);

        Decimal gridWidth = totalBaseAmount.divide(Decimal.valueOf(numberOfGrids));

        log.debug("Grid validation - currentPrice: {}, worstCasePrice: {}, baseAmount: {}, quoteAmount: {}, " +
                        "baseEquivalentQuote: {}, totalBaseAmount: {}, gridWidth: {}",
                currentPrice.format(), worstCasePrice.format(),
                baseAssetAmount != null ? baseAssetAmount.format() : "null",
                quoteAssetAmount.format(), baseEquivalentQuoteAmount.format(),
                totalBaseAmount.format(), gridWidth.format());

        return gridWidth;
    }

    /**
     * Generates grids from the request, wrapping any exceptions.
     */
    private List<GridDto> generateGrids(CreateStrategyRequest request) throws StrategyValidationException {
        List<GridDto> grids;
        try {
            grids = gridService.generateGrids(request);
        } catch (ParameterExtractorException e) {
            throw new BadRequestException(e.getMessage(), e);
        }

        if (grids.isEmpty()) {
            throw new BadRequestException("Request params generated an empty list of grids");
        }
        return grids;
    }

    /**
     * Retrieves the current price for the trading pair.
     * Uses the most recent candlestick available.
     *
     * @return the current price, or null if unable to retrieve
     */
    private Decimal getCurrentPrice(CreateStrategyRequest request) {
        try {
            Exchange exchange = request.getExchange();
            Market market = request.getMarket();
            IntervalType intervalType = request.getIntervalType() != null
                    ? request.getIntervalType()
                    : IntervalType.ONE_MINUTE;

            NormalizationRule normalizationRule = candleStickService.getNormalizationRule(exchange, market, intervalType);
            Date now = realTimeUtil.getActualTime();
            Date normalizedNow = IntervalUtils.normalizeDateByIntervalType(normalizationRule, now, intervalType);

            Optional<CandleStickDto> candleStick = candleStickService.getCandleStick(
                    normalizedNow,
                    request.getBaseAsset(),
                    request.getQuoteAsset(),
                    exchange,
                    market,
                    intervalType
            );

            if (candleStick.isPresent()) {
                Decimal price = candleStick.get().getClose();
                log.debug("Retrieved current price for {}{}: {}",
                        request.getBaseAsset(), request.getQuoteAsset(), price.format());
                return price;
            }

            log.warn("No candlestick found for {}{} at current time", request.getBaseAsset(), request.getQuoteAsset());
            return null;

        } catch (AssetServiceException e) {
            log.warn("Failed to retrieve current price for {}{}: {}", request.getBaseAsset(), request.getQuoteAsset(), e.getMessage());
            return null;
        }
    }

    /**
     * Calculates the worst-case price for validation purposes.
     * The worst case for minLotSize validation is when price is HIGHER,
     * because higher price means less base asset equivalent for the quote amount,
     * resulting in a smaller gridWidth.
     *
     * @param currentPrice the current market price
     * @return the worst-case price (currentPrice * (1 + margin/100))
     */
    private Decimal calculateWorstCasePrice(Decimal currentPrice) {
        int marginPercentage = gridValidationProperties.getPriceMarginPercentage();
        Decimal marginMultiplier = Decimal.valueOf(1).add(
                Decimal.valueOf(marginPercentage).divide(Decimal.valueOf(100))
        );
        return currentPrice.multiply(marginMultiplier);
    }

    /**
     * Checks if a Decimal value is null or equal to zero.
     */
    private boolean isNullOrZero(Decimal value) {
        return value == null || value.equalTo(Decimal.ZERO);
    }
}
