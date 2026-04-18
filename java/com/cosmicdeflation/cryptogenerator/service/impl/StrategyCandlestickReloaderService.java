package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.client.ImportRequestServiceClient;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.repository.TradingStrategyRepository;
import com.cosmicdeflation.cryptogenerator.specification.TradingStrategyFilterCriteria;
import com.cosmicdeflation.cryptogenerator.specification.TradingStrategySpecification;
import com.cosmicdeflation.cryptogenerator.strategy.util.StrategyUtil;
import jakarta.annotation.PostConstruct;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Log4j2
public class StrategyCandlestickReloaderService {

    @Autowired
    private TradingStrategyRepository tradingStrategyRepository;

    @Autowired
    private ImportRequestServiceClient importRequestServiceClient;

    @Autowired
    private StrategyUtil strategyUtil;


    @PostConstruct
    public void init() {
        log.info("Starting candlestick reload for active strategies...");
        reloadActiveStrategiesCandlesticks();
    }

    private void reloadActiveStrategiesCandlesticks() {

        TradingStrategyFilterCriteria filterCriteria = TradingStrategyFilterCriteria.builder()
                .status(TradingStrategy.Status.ACTIVE)
                .build();

        Specification<TradingStrategy> specification = TradingStrategySpecification.build(filterCriteria);
        List<TradingStrategy> activeStrategies = tradingStrategyRepository.findAll(specification);

        log.info("Found {} active strategies to reload candlesticks", activeStrategies.size());

        activeStrategies.stream()
                .forEach(strategy -> {
                            try {
                                log.info("Run Import candlesticks for strategy: {}", strategy.getId());
                                importRequestServiceClient.runCandlestickImport(strategy);
                                log.info("Sent candlestick reload request for strategy: {}", strategy.getId());
                            } catch (Exception e) {
                                log.error("Error reloading candlesticks for strategy: " + strategy.getId(), e);
                            }
                        }
                );
    }
}
