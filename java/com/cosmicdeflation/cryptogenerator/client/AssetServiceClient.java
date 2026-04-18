package com.cosmicdeflation.cryptogenerator.client;

import com.cosmicdeflation.cryptogenerator.dto.CandleStickDto;
import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.dto.NormalizationRule;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exchange.impl.NotValidStartException;
import com.cosmicdeflation.cryptogenerator.exchange.impl.SymbolNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;

public interface AssetServiceClient {

    Page<CandleStickDto> getAssetsPage(Date startDate, Date endDate, String baseAsset, String quoteAsset, Exchange exchange, Market market, IntervalType intervalType, Pageable pageable) throws AssetServiceException;

    boolean testSymbol(String baseAsset, String quoteAsset, Exchange exchange, Market market, IntervalType intervalType) throws SymbolNotFoundException, AssetServiceException;

    boolean testStart(Date start, String baseAsset, String quoteAsset, Exchange exchange, Market market, IntervalType intervalType) throws NotValidStartException, AssetServiceException;


    String getServiceUrl();

    NormalizationRule getNormalizationRule(Exchange exchange, Market market, IntervalType intervalType) throws AssetServiceException;

}
