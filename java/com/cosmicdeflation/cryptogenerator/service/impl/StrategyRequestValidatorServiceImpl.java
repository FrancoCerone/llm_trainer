package com.cosmicdeflation.cryptogenerator.service.impl;


import com.cosmicdeflation.cryptogenerator.client.AssetServiceClient;
import com.cosmicdeflation.cryptogenerator.dto.CreateStrategyRequest;
import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.dto.StrategyType;
import com.cosmicdeflation.cryptogenerator.dto.request.SymbolDto;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exchange.MarketApiProvider;
import com.cosmicdeflation.cryptogenerator.exchange.impl.NotValidStartException;
import com.cosmicdeflation.cryptogenerator.exchange.impl.SymbolNotFoundException;
import com.cosmicdeflation.cryptogenerator.service.StrategyRequestValidatorService;
import com.cosmicdeflation.cryptogenerator.service.validation.StrategyTypeValidator;
import com.cosmicdeflation.cryptogenerator.service.validation.StrategyValidatorRegistry;
import com.cosmicdeflation.cryptogenerator.strategy.util.StrategyUtil;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Log4j2
@Service
public class StrategyRequestValidatorServiceImpl implements StrategyRequestValidatorService {

    public static final String EXCHANGE_MARKET_NOT_IMPLEMENTED = "EXCHANGE_MARKET_NOT_IMPLEMENTED";
    public static final String ASSET_NOT_RECOGNIZED = "ASSET_NOT_RECOGNIZED";

    public static final String SYMBOL_LIST_NOT_BUILT = "SYMBOL_LIST_NOT_BUILT";
    public static final String START_DATE_GREATER_THAN_END_DATE = "START_DATE_GREATER_THAN_END_DATE";
    public static final String START_DATE_IS_NULL = "START_DATE_IS_NULL";
    public static final String SYMBOL_NOT_FOUND = "SYMBOL_NOT_FOUND";
    public static final String START_DATE_NOT_VALID = "START_DATE_NOT_VALID";

    MarketApiProvider marketApiProvider;

    StrategyUtil strategyUtil;

    AssetServiceClient assetServiceClient;

    StrategyValidatorRegistry strategyValidatorRegistry;

    public StrategyRequestValidatorServiceImpl(
            MarketApiProvider marketApiProvider,
            StrategyUtil strategyUtil,
            AssetServiceClient assetServiceClient,
            StrategyValidatorRegistry strategyValidatorRegistry) {

        this.marketApiProvider = marketApiProvider;
        this.strategyUtil = strategyUtil;
        this.assetServiceClient = assetServiceClient;
        this.strategyValidatorRegistry = strategyValidatorRegistry;
    }

    @Override
    public void validate(CreateStrategyRequest strategyRequest) throws StrategyValidationException {
        // Common validations
        validateDates(strategyRequest);
        validateExchangeAndMarket(strategyRequest);
        validateBaseQuoteAndProfitAndLossCurrency(strategyRequest);

        // Type-specific validations
        validateByStrategyType(strategyRequest);
    }

    private void validateByStrategyType(CreateStrategyRequest strategyRequest) throws StrategyValidationException {
        StrategyType strategyType = strategyRequest.getType();
        List<StrategyTypeValidator> validators = strategyValidatorRegistry.getValidators(strategyType);
        log.debug("Found {} type-specific validators for strategy type {}", validators.size(), strategyType);

        for (StrategyTypeValidator validator : validators) {
            log.debug("Running validator: {}", validator.getClass().getSimpleName());
            validator.validate(strategyRequest);
        }
    }

    private void validateDates(CreateStrategyRequest strategyRequest) throws StrategyValidationException {
        Date startDate = strategyRequest.getStartDate();
        Date endDate = strategyRequest.getEndDate();

        // 1. startDate deve essere sempre valorizzato
        if (startDate == null) {
            log.error(START_DATE_IS_NULL);
            throw new StrategyValidationException(START_DATE_IS_NULL);
        }

        // 2. endDate può essere null oppure, se valorizzata, deve essere > startDate
        if (endDate != null && endDate.compareTo(startDate) < 0) {
            log.error(START_DATE_GREATER_THAN_END_DATE +
                    " start: " + DateUtils.convertDateToString(startDate) +
                    " end: " + DateUtils.convertDateToString(endDate));
            throw new StrategyValidationException(START_DATE_GREATER_THAN_END_DATE +
                    " start: " + DateUtils.convertDateToString(startDate) +
                    " end: " + DateUtils.convertDateToString(endDate));
        }
        try {
            assetServiceClient.testSymbol(strategyRequest.getBaseAsset(), strategyRequest.getQuoteAsset(), strategyRequest.getExchange(), strategyRequest.getMarket(), strategyRequest.getIntervalType());
        } catch (SymbolNotFoundException e) {
            throw new StrategyValidationException(SYMBOL_NOT_FOUND + " -  " + e);
        } catch (AssetServiceException e) {
            throw new StrategyValidationException(e.getMessage());
        }
        try {
            assetServiceClient.testStart(startDate, strategyRequest.getBaseAsset(), strategyRequest.getQuoteAsset(), strategyRequest.getExchange(), strategyRequest.getMarket(), strategyRequest.getIntervalType());
        } catch (AssetServiceException e) {
            throw new StrategyValidationException(e.getMessage());
        } catch (NotValidStartException e) {
            throw new StrategyValidationException(START_DATE_NOT_VALID + ": " + e.getMessage());
        }

        // Se servono altri controlli sulle date, aggiungerli qui
    }

    private void validateBaseQuoteAndProfitAndLossCurrency(CreateStrategyRequest strategyRequest) throws StrategyValidationException {
        String baseAsset = strategyRequest.getBaseAsset();
        String quoteAsset = strategyRequest.getQuoteAsset();
        String profitAndLossCurrency = strategyRequest.getProfitAndLossCurrency();
        Market market = strategyRequest.getMarket();
        Exchange exchange = strategyRequest.getExchange();
        TradingStrategy tradingStrategy = TradingStrategy.builder()
                .baseAsset(baseAsset)
                .quoteAsset(quoteAsset)
                .profitAndLossCurrency(profitAndLossCurrency != null ? profitAndLossCurrency : quoteAsset)
                .exchange(exchange.name())
                .intervalType(strategyRequest.getIntervalType())
                .market(market.name()).build();
        List<SymbolDto> symbolList;
        try {
            symbolList = strategyUtil.buildSymbolList(tradingStrategy);
        } catch (SymbolNotFoundException e) {
            log.error(e.getMessage(), e);
            throw new StrategyValidationException(ASSET_NOT_RECOGNIZED + ": " + e);
        } catch (AssetServiceException e) {
            log.error(e.getMessage(), e);
            throw new StrategyValidationException(e.getMessage(), e);
        }
        if (symbolList.isEmpty()) {
            log.error(SYMBOL_LIST_NOT_BUILT + " :"
                    + " baseAsset: " + tradingStrategy.getBaseAsset()
                    + " quoteAsset: " + tradingStrategy.getQuoteAsset()
                    + " profitAndLossCurrency:" + profitAndLossCurrency);
            throw new StrategyValidationException(
                    SYMBOL_LIST_NOT_BUILT + " :"
                            + " baseAsset: " + tradingStrategy.getBaseAsset()
                            + " quoteAsset: " + tradingStrategy.getQuoteAsset()
                            + " profitAndLossCurrency:" + profitAndLossCurrency);
        }
    }


    private void validateExchangeAndMarket(CreateStrategyRequest strategyRequest) throws StrategyValidationException {
        Exchange exchange = strategyRequest.getExchange();
        Market market = strategyRequest.getMarket();
        try {
            marketApiProvider.getMarketApi(exchange, market);
        } catch (IllegalArgumentException e) {
            throw new StrategyValidationException(EXCHANGE_MARKET_NOT_IMPLEMENTED + ": " + exchange + "-" + market);
        }
    }


}
