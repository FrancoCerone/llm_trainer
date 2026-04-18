package com.cosmicdeflation.cryptogenerator.client;

import com.cosmicdeflation.cryptogenerator.dto.ImportRequestDto;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.ImportRequestServiceException;

import java.util.Date;
import java.util.List;

public interface ImportRequestServiceClient {

    void runCandlestickImport(TradingStrategy tradingStrategy) throws ImportRequestServiceException;

    List<ImportRequestDto> searchImportRequests(
            Date startDate,
            Date endDate,
            String baseAsset,
            String quoteAsset,
            String exchange,
            String market,
            String intervalType
    );
}
