package com.cosmicdeflation.cryptogenerator.client.impl;

import com.cosmicdeflation.cryptogenerator.client.AssetServiceClient;
import com.cosmicdeflation.cryptogenerator.client.BaseServiceClient;
import com.cosmicdeflation.cryptogenerator.configuration.AssetServicePropertiesConfiguration;
import com.cosmicdeflation.cryptogenerator.configuration.CacheConfig;
import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exception.clientIOException.BadRequestException;
import com.cosmicdeflation.cryptogenerator.exception.clientIOException.NotFoundException;
import com.cosmicdeflation.cryptogenerator.exchange.impl.NotValidStartException;
import com.cosmicdeflation.cryptogenerator.exchange.impl.SymbolNotFoundException;
import com.cosmicdeflation.cryptogenerator.factory.PageableFilterFactory;
import com.cosmicdeflation.cryptogenerator.utils.CacheCandlestickKeyGenerator;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import lombok.extern.log4j.Log4j2;
import org.joda.time.Interval;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.cosmicdeflation.cryptogenerator.utils.DateUtils.convertFromCustomFormat;

@Service
@Log4j2
public class AssetServiceClientImpl extends BaseServiceClient<Page<CandleStickDto>> implements AssetServiceClient {

    public static final String API_BASE_URL = "/api/candleStick";
    private final AssetServicePropertiesConfiguration assetServicePropertiesConfiguration;

    private final CacheCandlestickKeyGenerator candlestickKeyGenerator;

    private final CacheManager cacheManager;

    @Autowired
    public AssetServiceClientImpl(AssetServicePropertiesConfiguration properties, CacheCandlestickKeyGenerator candlestickKeyGenerator, CacheManager cacheManager) {
        this.assetServicePropertiesConfiguration = properties;
        this.candlestickKeyGenerator = candlestickKeyGenerator;
        this.cacheManager = cacheManager;
    }

    @Override
    protected String getUsername() {
        return assetServicePropertiesConfiguration.getUsername();
    }

    @Override
    protected String getPassword() {
        return assetServicePropertiesConfiguration.getPassword();
    }

    @Override
    protected String getSchema() {
        return assetServicePropertiesConfiguration.getSchema();
    }

    @Override
    protected String getHost() {
        return assetServicePropertiesConfiguration.getHost();
    }

    @Override
    protected Integer getPort() {
        return assetServicePropertiesConfiguration.getPort();
    }

    @Override
    public Page<CandleStickDto> getAssetsPage(Date startDate, Date endDate, String baseAsset,
                                              String quoteAsset, Exchange exchange, Market market,
                                              IntervalType intervalType, Pageable pageable) throws AssetServiceException {
        List<CandleStickDto> cachedCandlesticks = new ArrayList<>();
        PageableFilterDto pageableFilter = PageableFilterFactory.buildPageable(startDate, endDate, intervalType, pageable);
        List<Interval> intervals = buildIntervals(pageableFilter, intervalType);
        boolean allInCache = true;

        for (Interval interval : intervals) {
            String cacheKey = candlestickKeyGenerator.generateCacheKey(
                    interval.getStart().toDate(),
                    interval.getEnd().toDate(),
                    baseAsset, quoteAsset,
                    intervalType.name(),
                    exchange.name(),
                    market.name());
            CandleStickDto cachedCandle = cacheManager.getCache(CacheConfig.CANDLESTICK_CACHE_NAME).get(cacheKey, CandleStickDto.class);
            if (cachedCandle != null && !cachedCandle.isTemporary()) {
                cachedCandlesticks.add(cachedCandle);
            } else {
                allInCache = false;
                break;
            }
        }

        if (allInCache) {
            return new PageImpl<>(cachedCandlesticks, pageable, pageableFilter.getTotalElemnt());
        } else {
            String candleSticksApiUrl = builGetCandleStickdUrl(
                    DateUtils.convertDateToString(startDate),
                    DateUtils.convertDateToString(endDate),
                    baseAsset,
                    quoteAsset,
                    exchange.name(),
                    market.name(),
                    intervalType.name(),
                    pageable.getPageNumber(),
                    pageable.getPageSize());

            try {
                Page<CandleStickDto> candleStickPage = callExternalService(candleSticksApiUrl);
                candleStickPage.forEach(candleStick -> {
                    if (!candleStick.isTemporary()) {
                        String cacheKey = candlestickKeyGenerator.generateCacheKey(candleStick);
                        cacheManager.getCache(CacheConfig.CANDLESTICK_CACHE_NAME).put(cacheKey, candleStick);
                    }
                });
                return candleStickPage;
            } catch (RestClientException e) {
                log.error(e.getMessage());
                throw new AssetServiceException("Can't invoke service with this URL: " + candleSticksApiUrl, e);
            }
        }
    }

    private List<Interval> buildIntervals(PageableFilterDto pageableFilter, IntervalType intervalType) throws AssetServiceException {
        try {
            List<Interval> intervals = new ArrayList<>();
            long startMillisecond = pageableFilter.getStartTime().getTime();
            long endMillisecond = pageableFilter.getEndTime().getTime();
            long multiplierByInterval = intervalType.milliseconds();
            for (long i = startMillisecond; i < endMillisecond; i += multiplierByInterval) {
                Date openTime = DateUtils.convertToUtcDate(i);
                Date closeTime = DateUtils.convertToUtcDate(i + multiplierByInterval - 1000);
                intervals.add(new Interval(openTime.getTime(), closeTime.getTime()));
            }
            return intervals;
        } catch (IllegalArgumentException e) {
            throw new AssetServiceException(e.getMessage(), e);
        }
    }

    @Override
    @Cacheable(value = CacheConfig.TEST_SYMBOL_CACHE_NAME)
    public boolean testSymbol(String baseAsset, String quoteAsset, Exchange exchange, Market market, IntervalType intervalType) throws SymbolNotFoundException, AssetServiceException {
        String url = buildTestSymbolUrl(
                baseAsset,
                quoteAsset,
                exchange.name(),
                market.name(),
                intervalType.name());
        HttpHeaders headers = createHeaders();
        HttpEntity<String> httpEntity = createHttpEntity(headers);
        RestTemplate restTemplate = createRestTemplateWithBasicAuth();
        try {
            restTemplate.exchange(url, HttpMethod.HEAD, httpEntity, new ParameterizedTypeReference<>() {
            });
        } catch (NotFoundException e) {
            throw new SymbolNotFoundException(baseAsset, quoteAsset, exchange, market, intervalType);
        } catch (RestClientException e) {
            log.error(e.getMessage());
            throw new AssetServiceException("Can't invoke testSymbol: " + url, e);
        }
        return true;
    }

    @Override
    @Cacheable(value = CacheConfig.TEST_START_CACHE_NAME)
    public boolean testStart(Date start, String baseAsset, String quoteAsset, Exchange exchange, Market market, IntervalType intervalType) throws NotValidStartException, AssetServiceException {
        String url = buildTestStartUrl(
                DateUtils.convertDateToString(start),
                baseAsset,
                quoteAsset,
                exchange.name(),
                market.name(),
                intervalType.name());
        HttpHeaders headers = createHeaders();
        HttpEntity<String> httpEntity = createHttpEntity(headers);
        RestTemplate restTemplate = createRestTemplateWithBasicAuth();
        try {
            restTemplate.exchange(url, HttpMethod.GET, httpEntity, new ParameterizedTypeReference<>() {
            });
        } catch (BadRequestException e) {
            throw new NotValidStartException(start, baseAsset, quoteAsset, exchange, market, intervalType, e.getMessage());
        } catch (RestClientException e) {
            log.error(e.getMessage());
            throw new AssetServiceException("Can't invoke testStart: " + url, e);
        }
        return true;
    }


    @Override
    @Cacheable(value = CacheConfig.GET_NORMALIZATION_RULE_CACHE_NAME)
    public NormalizationRule getNormalizationRule(Exchange exchange, Market market, IntervalType intervalType) throws AssetServiceException {
        String url = buildNormalizationRuleUrl(
                exchange.name(),
                market.name(),
                intervalType.name());
        HttpHeaders headers = createHeaders();
        HttpEntity<String> httpEntity = createHttpEntity(headers);
        RestTemplate restTemplate = createRestTemplateWithBasicAuth();
        try {
            ResponseEntity<NormalizationRule> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    httpEntity,
                    new ParameterizedTypeReference<>() {
                    }
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            } else {
                log.warn("No NormalizationRule found for URL: {}", url);
                return null;
            }
        } catch (RestClientException e) {
            log.error("Error calling getNormalizationRule: {}", e.getMessage(), e);
            throw new AssetServiceException("Can't invoke getNormalizationRule : " + url, e);
        }

    }


    @Override
    public Page<CandleStickDto> callExternalService(String url) throws RestClientException {
        try {
            HttpHeaders headers = createHeaders();
            HttpEntity<String> httpEntity = createHttpEntity(headers);
            RestTemplate restTemplate = createRestTemplateWithBasicAuth();

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(url, HttpMethod.GET, httpEntity, new ParameterizedTypeReference<>() {
            });

            List<CandleStickDto> content = convertToCandleStickDtoList(
                    response.getBody().get("content") != null ?
                            (List<Map<String, Object>>) response.getBody().get("content") :
                            Collections.emptyList());

            int totalElements = response.getBody().get("totalElements") != null ? ((Number) response.getBody().get("totalElements")).intValue() : 0;
            int size = response.getBody().get("size") != null ? ((Number) response.getBody().get("size")).intValue() : 1;
            int number = response.getBody().get("number") != null ? ((Number) response.getBody().get("number")).intValue() : 0;

            Pageable pageable = PageRequest.of(number, size);
            return new PageImpl<>(content, pageable, totalElements);
        } catch (Exception e) {
            throw new RestClientException("Error while calling external service: " + e.getMessage(), e);
        }
    }

    @Override
    public String getServiceUrl() {
        return getUri() + API_BASE_URL;
    }


    private List<CandleStickDto> convertToCandleStickDtoList(List<Map<String, Object>> contentList) {
        List<CandleStickDto> candleSticks = new ArrayList<>();
        for (Map<String, Object> item : contentList) {
            CandleStickDto dto = new CandleStickDto();

            dto.setId((Integer) item.get("id"));
            dto.setInterval((String) item.get("interval"));

            dto.setOpenTime(convertFromCustomFormat((String) item.get("openTime"), DateTimeFormatter.ISO_OFFSET_DATE_TIME));
            dto.setOpen(getDecimalValueByKey(item, "open"));
            dto.setHigh(getDecimalValueByKey(item, "high"));
            dto.setLow(getDecimalValueByKey(item, "low"));
            dto.setClose(getDecimalValueByKey(item, "close"));
            dto.setVolume(getDecimalValueByKey(item, "volume"));

            dto.setCloseTime(convertFromCustomFormat((String) item.get("closeTime"), DateTimeFormatter.ISO_OFFSET_DATE_TIME));
            dto.setNumberOfTrades(getLongValueByKey(item, "numberOfTrades"));
            dto.setTakerBuyBaseAssetVolume(getDecimalValueByKey(item, "takerBuyBaseAssetVolume"));
            dto.setTakerBuyQuoteAssetVolume(getDecimalValueByKey(item, "takerBuyQuoteAssetVolume"));
            dto.setBaseAsset((String) item.get("baseAsset"));
            dto.setQuoteAsset((String) item.get("quoteAsset"));
            dto.setExchange(Exchange.valueOf((String) item.get("exchange")));
            dto.setMarket(Market.valueOf((String) item.get("market")));

            candleSticks.add(dto);
        }
        return candleSticks;
    }


    public String builGetCandleStickdUrl(String startDate, String endDate, String baseAsset, String quoteAsset, String exchange, String market, String intervalType, int pageNumber, int pageSize) {
        return getServiceUrl() + "?" +
                "startDate=" + encodeStringDate(startDate) + "&" +
                "endDate=" + encodeStringDate(endDate) + "&" +
                "baseAsset=" + encodeURIComponent(baseAsset) + "&" +
                "quoteAsset=" + encodeURIComponent(quoteAsset) + "&" +
                "exchange=" + encodeURIComponent(exchange) + "&" +
                "market=" + encodeURIComponent(market) + "&" +
                "intervalType=" + encodeURIComponent(intervalType) + "&" +
                "page=" + pageNumber + "&" +
                "size=" + pageSize;
    }


    public String buildTestSymbolUrl(String baseAsset, String quoteAsset, String exchange, String market, String intervalType) {
        return getServiceUrl() +
                "/testSymbol" + "?" +
                "baseAsset=" + encodeURIComponent(baseAsset) + "&" +
                "quoteAsset=" + encodeURIComponent(quoteAsset) + "&" +
                "exchange=" + encodeURIComponent(exchange) + "&" +
                "market=" + encodeURIComponent(market) + "&" +
                "intervalType=" + encodeURIComponent(intervalType);
    }

    public String buildTestStartUrl(String startDate, String baseAsset, String quoteAsset, String exchange, String market, String intervalType) {
        return getServiceUrl() +
                "/testStart" + "?" +
                "startDate=" + encodeStringDate(startDate) + "&" +
                "baseAsset=" + encodeURIComponent(baseAsset) + "&" +
                "quoteAsset=" + encodeURIComponent(quoteAsset) + "&" +
                "exchange=" + encodeURIComponent(exchange) + "&" +
                "market=" + encodeURIComponent(market) + "&" +
                "intervalType=" + encodeURIComponent(intervalType);
    }

    public String buildNormalizationRuleUrl(String exchange, String market, String intervalType) {
        return getServiceUrl() +
                "/normalizationRule" + "?" +
                "exchange=" + encodeURIComponent(exchange) + "&" +
                "market=" + encodeURIComponent(market) + "&" +
                "intervalType=" + encodeURIComponent(intervalType);
    }
}
