package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.dto.CandleStickDto;
import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.dto.NormalizationRule;
import com.cosmicdeflation.cryptogenerator.dto.request.SymbolDto;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exchange.impl.SymbolNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface CandleStickService {


    // Not Pageable but calls the pageable
    List<CandleStickDto> getCandleSticksBySymbol(Date startDate, Date endDate, SymbolDto symbol, Exchange exchange, Market market, IntervalType intervalType) throws AssetServiceException;

    // Not Pageable but calls the pageable
    List<CandleStickDto> getCandleSticks(Date startDate, Date endDate, String baseAsset, String quoteAsset, Exchange exchange, Market market, IntervalType intervalType) throws AssetServiceException;

    //  Pageable but calls the pageable
    Optional<CandleStickDto> getCandleStick(Date date, String baseAsset, String quoteAsset, Exchange exchange, Market market, IntervalType intervalType) throws AssetServiceException;

    // Pageable
    Page<CandleStickDto> getCandleSticks(Date startDate, Date endDate, String baseAsset, String quoteAsset, Exchange exchange, Market market, IntervalType intervalType, Pageable pageable) throws AssetServiceException;

    Optional<CandleStickDto> getPreviousCandleStick(CandleStickDto candleStick) throws AssetServiceException;

    List<CandleStickDto> getPreviousCandleSticks(CandleStickDto candleStick, int numberOfCandles) throws AssetServiceException;

    void testSymbol(String baseAsset, String quoteAsset, Exchange exchange, Market market, IntervalType intervalType) throws SymbolNotFoundException, AssetServiceException;

    NormalizationRule getNormalizationRule(Exchange exchange, Market market, IntervalType intervalType) throws AssetServiceException;
}
