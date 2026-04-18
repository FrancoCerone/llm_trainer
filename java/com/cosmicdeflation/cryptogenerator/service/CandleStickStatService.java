package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.dto.CandleStickStat;
import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;

import java.util.Date;

public interface CandleStickStatService {

    CandleStickStat getCandleStickStat(TradingStrategy strategy) throws AssetServiceException;

    CandleStickStat getCandleStickStat(
            Date startDate, Date endDate,
            String baseAsset, String quoteAsset,
            Exchange exchange, Market market, IntervalType intervalType
    ) throws AssetServiceException;
}
