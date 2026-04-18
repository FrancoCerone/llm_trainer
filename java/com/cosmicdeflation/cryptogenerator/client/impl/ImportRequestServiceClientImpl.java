package com.cosmicdeflation.cryptogenerator.client.impl;

import com.cosmicdeflation.cryptogenerator.client.AssetServiceClient;
import com.cosmicdeflation.cryptogenerator.client.ImportRequestServiceClient;
import com.cosmicdeflation.cryptogenerator.client.ImportServiceFeignClient;
import com.cosmicdeflation.cryptogenerator.dto.ImportRequestDto;
import com.cosmicdeflation.cryptogenerator.dto.request.SymbolDto;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exception.ImportRequestServiceException;
import com.cosmicdeflation.cryptogenerator.exchange.impl.SymbolNotFoundException;
import com.cosmicdeflation.cryptogenerator.strategy.util.StrategyUtil;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@Log4j2
public class ImportRequestServiceClientImpl implements ImportRequestServiceClient {

    @Autowired
    private AssetServiceClient assetServiceClient;


    @Autowired
    private ImportServiceFeignClient importServiceFeignClient;


    @Autowired
    private StrategyUtil strategyUtil;

    @Override
    public void runCandlestickImport(TradingStrategy tradingStrategy) throws ImportRequestServiceException {
        Date startDate = strategyUtil.buildStartDate(tradingStrategy);
        Date endDate = strategyUtil.buildEndDate(tradingStrategy);

        List<SymbolDto> symbolsToImport;
        try {
            symbolsToImport = strategyUtil.buildSymbolList(tradingStrategy);
            for (SymbolDto symbol : symbolsToImport) {
                try {
                    ImportRequestDto importRequest = ImportRequestDto.builder()
                            .startDate(startDate)
                            .endDate(endDate)
                            .baseAsset(symbol.getBaseAsset())
                            .quoteAsset(symbol.getQuoteAsset())
                            .exchange(tradingStrategy.getExchange())
                            .market(tradingStrategy.getMarket())
                            .service(assetServiceClient.getServiceUrl())
                            .intervalType(tradingStrategy.getIntervalType().name()).build();
                    importServiceFeignClient.createImportRequest(importRequest);

                } catch (Exception e) {
                    log.error("Can't invoke CandlestickImport for {}-{}: {}", symbol.getBaseAsset(), symbol.getQuoteAsset(), e.getMessage(), e);
                    throw new ImportRequestServiceException("Can't invoke CandlestickImport: " + e.getMessage(), e);
                }
            }

        } catch (SymbolNotFoundException e) {
            throw new ImportRequestServiceException("Can't invoke import, symbol not found", e);
        } catch (AssetServiceException e) {
            throw new ImportRequestServiceException("Can't invoke import, assetService exception: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ImportRequestDto> searchImportRequests(
            Date startDate, Date endDate,
            String baseAsset, String quoteAsset,
            String exchange, String market,
            String intervalType
    ) {
        return importServiceFeignClient.searchImportRequests(
                DateUtils.convertDateToString(startDate),
                DateUtils.convertDateToString(endDate),
                baseAsset, quoteAsset,
                exchange, market,
                intervalType
        );
    }


}
