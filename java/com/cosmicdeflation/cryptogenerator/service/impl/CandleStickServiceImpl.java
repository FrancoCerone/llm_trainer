package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.client.AssetServiceClient;
import com.cosmicdeflation.cryptogenerator.dto.CandleStickDto;
import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.dto.NormalizationRule;
import com.cosmicdeflation.cryptogenerator.dto.request.SymbolDto;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exchange.MarketApi;
import com.cosmicdeflation.cryptogenerator.exchange.MarketApiProvider;
import com.cosmicdeflation.cryptogenerator.exchange.impl.SymbolNotFoundException;
import com.cosmicdeflation.cryptogenerator.service.CandleStickService;
import com.cosmicdeflation.cryptogenerator.utils.CandleStickUtils;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static com.cosmicdeflation.cryptogenerator.dto.CandleStickDto.isMissing;

@Service
@Slf4j
@RequiredArgsConstructor
public class CandleStickServiceImpl implements CandleStickService {

    private final MarketApiProvider marketApiProvider;
    private final CandleStickUtils candleStickUtils;
    private final AssetServiceClient assetServiceClient;


    @Override
    public Optional<CandleStickDto> getCandleStick(Date date, String baseAsset, String quoteAsset, Exchange exchange, Market market, IntervalType intervalType) throws AssetServiceException {
        long multiplierByInterval = intervalType.milliseconds();
        Date endDate = DateUtils.convertToUtcDate(date.getTime() + multiplierByInterval);
        List<CandleStickDto> assetList;
        Page<CandleStickDto> assetsPage = getCandleSticks(date, endDate, baseAsset, quoteAsset, exchange, market, intervalType, Pageable.ofSize(1));
        assetList = assetsPage.getContent();
        if (assetList == null || assetList.isEmpty() || assetList.get(0) == null) {
            log.warn("can't revtrieve candleStick return NULL or Empty list!!");
            return Optional.empty();
        }
        CandleStickDto candleStickDto = assetList.get(0);
        if (isMissing().test(candleStickDto)) {
            return Optional.empty();
        } else {
            return Optional.of(candleStickDto);
        }
    }

    @Override
    public List<CandleStickDto> getCandleSticksBySymbol(Date startDate, Date endDate, SymbolDto symbol, Exchange exchange, Market market, IntervalType intervalType) throws AssetServiceException {
        return getCandleSticks(startDate, endDate, symbol.getBaseAsset(), symbol.getQuoteAsset(), exchange, market, intervalType);
    }


    @Override
    public Page<CandleStickDto> getCandleSticks(Date startDate, Date endDate, String baseAsset, String quoteAsset, Exchange exchange, Market market, IntervalType intervalType, Pageable pageable) throws AssetServiceException {
        return assetServiceClient.getAssetsPage(startDate, endDate, baseAsset, quoteAsset, exchange, market, intervalType, pageable);
    }


    @Override
    public List<CandleStickDto> getCandleSticks(Date startDate, Date endDate, String baseAsset, String quoteAsset, Exchange exchange, Market market, IntervalType intervalType) throws AssetServiceException {
        int pageNumber = 0;
        MarketApi marketApi = marketApiProvider.getMarketApi(exchange, market);
        int pageSize = marketApi.getCandleStickLimit();
        Sort sort = Sort.by(Sort.Direction.DESC, "date"); // Ordinamento per la proprietà "date" in ordine discendente

        List<CandleStickDto> allCandleSticks = new ArrayList<>();
        Page<CandleStickDto> candleSticksPage;

        do {
            Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
            candleSticksPage = getCandleSticks(startDate, endDate, baseAsset, quoteAsset, exchange, market, intervalType, pageable);
            allCandleSticks.addAll(candleSticksPage.getContent());
            pageNumber++;
        } while (candleSticksPage.hasNext());

        return allCandleSticks;
    }

    @Override
    public List<CandleStickDto> getPreviousCandleSticks(CandleStickDto candleStick, int numberOfCandles) throws AssetServiceException {
        List<CandleStickDto> candleSticks = new ArrayList<>();
        CandleStickDto currentCandle = candleStick;

        for (int i = 0; i < numberOfCandles; i++) {
            Date previousCandleStickDate = candleStickUtils.getPreviousCandleStickDate(currentCandle);
            Exchange exchange = currentCandle.getExchange();
            Market market = currentCandle.getMarket();
            IntervalType intervalType = IntervalType.valueOf(currentCandle.getInterval());

            Optional<CandleStickDto> previous = getCandleStick(previousCandleStickDate, currentCandle.getBaseAsset(), currentCandle.getQuoteAsset(), exchange, market, intervalType);

            if (previous.isPresent()) {
                candleSticks.add(previous.get());
                currentCandle = previous.get();
            } else {
                break;
            }
        }

        return candleSticks;
    }


    @Override
    public Optional<CandleStickDto> getPreviousCandleStick(CandleStickDto candleStick) throws AssetServiceException {
        List<CandleStickDto> result = getPreviousCandleSticks(candleStick, 1);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    @Override
    public void testSymbol(String baseAsset, String quoteAsset, Exchange exchange, Market market, IntervalType intervalType) throws SymbolNotFoundException, AssetServiceException {
        assetServiceClient.testSymbol(baseAsset, quoteAsset, exchange, market, intervalType);
    }

    @Override
    public NormalizationRule getNormalizationRule(Exchange exchange, Market market, IntervalType intervalType) throws AssetServiceException {
        return assetServiceClient.getNormalizationRule(exchange, market, intervalType);
    }
}
