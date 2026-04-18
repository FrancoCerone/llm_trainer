package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.dto.StrategyType;
import com.cosmicdeflation.cryptogenerator.dto.response.TopProfitableStrategyDto;
import com.cosmicdeflation.cryptogenerator.entity.TopProfitableStrategyViewEntity;
import com.cosmicdeflation.cryptogenerator.factory.TopProfitableStrategyFactory;
import com.cosmicdeflation.cryptogenerator.repository.TopProfitableStrategyViewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TopProfitableStrategyServiceImpl {

    private static final int DEFAULT_LIMIT = 10;
    private static final int MAX_LIMIT = 50;

    private final TopProfitableStrategyViewRepository topProfitableStrategyViewRepository;

    public List<TopProfitableStrategyDto> getTopProfitableStrategies(StrategyType strategyType, Integer limit) {
        int effectiveLimit = limit == null ? DEFAULT_LIMIT : Math.max(1, Math.min(limit, MAX_LIMIT));
        List<TopProfitableStrategyViewEntity> topStrategies;
        if (strategyType == null) {
            topStrategies = topProfitableStrategyViewRepository.findAllByOrderByCalculatedPnlDesc(PageRequest.of(0, effectiveLimit));
        } else {
            topStrategies = topProfitableStrategyViewRepository
                    .findByStrategyTypeOrderByCalculatedPnlDesc(strategyType.name(), PageRequest.of(0, effectiveLimit));
        }

        return topStrategies.stream()
                .map(TopProfitableStrategyFactory::create)
                .toList();
    }
}
