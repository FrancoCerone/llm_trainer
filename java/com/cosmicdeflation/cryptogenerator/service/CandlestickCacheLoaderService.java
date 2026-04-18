package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.configuration.CacheConfig;
import com.cosmicdeflation.cryptogenerator.dto.CandleStickDto;
import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.ImportRequestDto;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.dto.request.SymbolDto;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exchange.impl.SymbolNotFoundException;
import com.cosmicdeflation.cryptogenerator.repository.TradingStrategyRepository;
import com.cosmicdeflation.cryptogenerator.specification.TradingStrategyFilterCriteria;
import com.cosmicdeflation.cryptogenerator.specification.TradingStrategySpecification;
import com.cosmicdeflation.cryptogenerator.strategy.util.StrategyUtil;
import com.cosmicdeflation.cryptogenerator.utils.CacheCandlestickKeyGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
public class CandlestickCacheLoaderService {

    private final CandleStickService candleStickService;
    private final CacheCandlestickKeyGenerator candlestickKeyGenerator;
    private final CacheManager cacheManager;
    private final StrategyUtil strategyUtil;
    private final IterationService iterationService;
    private final TradingStrategyRepository strategyRepository;
    private final TradingStrategyService tradingStrategyService;

    public void load(ImportRequestDto dto) {
        log.info("Loading candlesticks into cache for {}", dto);

        List<CandleStickDto> candleSticks = null;
        try {
            candleSticks = candleStickService.getCandleSticks(
                    dto.getStartDate(),
                    dto.getEndDate(),
                    dto.getBaseAsset(),
                    dto.getQuoteAsset(),
                    Exchange.valueOf(dto.getExchange()),
                    Market.valueOf(dto.getMarket()),
                    IntervalType.valueOf(dto.getIntervalType())
            );
        } catch (AssetServiceException e) {
            log.error("Error during candlestick import", e);
            updateStrategiesInError(dto, e);
        }

        Cache cache = cacheManager.getCache(CacheConfig.CANDLESTICK_CACHE_NAME);

        candleSticks.stream()
                .filter(c -> !c.isTemporary())
                .forEach(c -> cache.put(candlestickKeyGenerator.generateCacheKey(c), c));

        log.info("Candlestick cache loading completed for {}", dto);
    }


    private void updateStrategiesInError(ImportRequestDto dto, Exception e) {
        List<TradingStrategy> allStrategies = new ArrayList<>();

        // di quelle attive metto in errore solo quelle che sono in simulazione (quelle in prod evitiamo dato che potrebbero avere ordini aperti)
        allStrategies.addAll(findStrategiesByDtoRequestAndStatus(dto, TradingStrategy.Status.ACTIVE)
                .stream().filter(s -> s.isSimulation()).toList());
        allStrategies.addAll(findStrategiesByDtoRequestAndStatus(dto, TradingStrategy.Status.TO_RUN));

        allStrategies.forEach(strategy -> {
            try {
                if (isAffectedByImport(strategy, dto)) {
                    tradingStrategyService.updateToErrorAndLogException(strategy, e);
                }
            } catch (Exception ex) {
                log.error("Error while evaluating or updating strategy {}", strategy.getId(), ex);
                // TODO: qua potremmo valutare il tipo di errore per capire se merita mettere qualche strtegia in ERROR
            }
        });
    }

    private boolean isAffectedByImport(TradingStrategy strategy, ImportRequestDto importedDto) throws AssetServiceException, SymbolNotFoundException {
        SymbolDto importedSymbol = SymbolDto.builder()
                .baseAsset(importedDto.getBaseAsset())
                .quoteAsset(importedDto.getQuoteAsset())
                .build();

        List<SymbolDto> symbols = strategyUtil.buildSymbolList(strategy);
        return symbols.contains(importedSymbol);
    }

    private List<TradingStrategy> findStrategiesByDtoRequestAndStatus(ImportRequestDto dto, TradingStrategy.Status status) {
        TradingStrategyFilterCriteria criteria = TradingStrategyFilterCriteria.builder()
                .startDateGreaterOrThanOrEqualTo(dto.getStartDate())
                .endDateLessThanOrEqualTo(dto.getEndDate())
                .exchange(dto.getExchange())
                .market(dto.getMarket())
                .intervalType(IntervalType.valueOf(dto.getIntervalType()))
                .status(status)
                .build();
        Specification<TradingStrategy> specification =
                TradingStrategySpecification.build(criteria);

        return strategyRepository.findAll(specification);
    }

}
