package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.client.ImportRequestServiceClient;
import com.cosmicdeflation.cryptogenerator.dto.ImportRequestDto;
import com.cosmicdeflation.cryptogenerator.dto.IterationDto;
import com.cosmicdeflation.cryptogenerator.dto.request.SymbolDto;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exchange.impl.SymbolNotFoundException;
import com.cosmicdeflation.cryptogenerator.rabbit.AmqpService;
import com.cosmicdeflation.cryptogenerator.repository.TradingStrategyRepository;
import com.cosmicdeflation.cryptogenerator.specification.TradingStrategyFilterCriteria;
import com.cosmicdeflation.cryptogenerator.specification.TradingStrategySpecification;
import com.cosmicdeflation.cryptogenerator.strategy.util.StrategyUtil;
import com.cosmicdeflation.cryptogenerator.utils.IntervalUtils;
import com.cosmicdeflation.cryptogenerator.utils.RealTimeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@Log4j2
@RequiredArgsConstructor
public class StrategyLauncherService {


    private static final String COMPLETED = "COMPLETED";
    private final TradingStrategyService tradingStrategyService;
    private final TradingStrategyRepository tradingStrategyRepository;
    private final IterationService iterationService;
    private final AmqpService amqpService;
    private final StrategyUtil strategyUtil;
    private final ImportRequestServiceClient importRequestService;
    private final RealTimeUtil realTimeUtil;

    public void launchIfReady(ImportRequestDto dto) {
        List<TradingStrategy> runnableStrategies = findStrategiesByDtoRequestAndStatus(dto, TradingStrategy.Status.TO_RUN);
        runnableStrategies.stream()
                .filter(strategy -> allImportsCompleted(strategy))
                .forEach(this::activateStrategySafely);
    }

    private boolean allImportsCompleted(TradingStrategy strategy) {
        final List<SymbolDto> requiredSymbols;

        try {
            requiredSymbols = strategyUtil.buildSymbolList(strategy);
        } catch (SymbolNotFoundException | AssetServiceException e) {
            log.error(
                    "Unable to build symbol list for strategy {}, reasons: {}",
                    strategy.getId(),
                    e.getMessage(),
                    e
            );
            tradingStrategyService.updateToErrorAndLogException(strategy, e);
            return false;
        }

        for (SymbolDto symbol : requiredSymbols) {
            List<ImportRequestDto> imports = Collections.emptyList();
            try {
                imports = importRequestService.searchImportRequests(
                        strategy.getStartDate(),
                        strategy.getEndDate().after(
                                realTimeUtil.getActualTime()) ?
                                IntervalUtils.removeTime(strategy.getRowDate(), strategy.getIntervalType())
                                : strategy.getEndDate(),
                        symbol.getBaseAsset(),
                        symbol.getQuoteAsset(),
                        strategy.getExchange(),
                        strategy.getMarket(),
                        strategy.getIntervalType().name()
                );
            } catch (Exception e) {
                log.error("Unable to Search import request: " + e.getMessage(), e);
                iterationService.logExceptionErrorOnIteration(strategy, e);
            }

            boolean hasCompletedImport = imports.stream()
                    .anyMatch(i -> COMPLETED.equals(i.getStatus()));

            if (!hasCompletedImport) {
                log.debug(
                        "Strategy {} waiting for import {} / {}",
                        strategy.getId(),
                        symbol.getBaseAsset(),
                        symbol.getQuoteAsset()
                );
                return false;
            }
        }

        return true;
    }

    private List<TradingStrategy> findStrategiesByDtoRequestAndStatus(
            ImportRequestDto dto,
            TradingStrategy.Status status) {

        TradingStrategyFilterCriteria criteria = TradingStrategyFilterCriteria.builder()
                .startDateGreaterOrThanOrEqualTo(dto.getStartDate())
                .exchange(dto.getExchange())
                .market(dto.getMarket())
                .intervalType(IntervalType.valueOf(dto.getIntervalType()))
                .status(status)
                .build();

        Specification<TradingStrategy> specification = TradingStrategySpecification.build(criteria);

        return tradingStrategyService.findBySpecification(specification)
                .stream()
                .filter(strategy ->
                        strategy.getEndDate().after(realTimeUtil.getActualTime()) ||
                                strategy.getEndDate().compareTo(dto.getEndDate()) <= 0
                )
                .toList();
    }

    private void activateStrategySafely(TradingStrategy strategy) {
        try {
            log.info("Activating strategy {}", strategy.getId());

            strategy.setStatus(TradingStrategy.Status.ACTIVE);
            tradingStrategyRepository.save(strategy);

            amqpService.convertAndSendToListenerQueue(
                    IterationDto.builder()
                            .strategyId(strategy.getId())
                            .build()
            );
        } catch (Exception ex) {
            log.error("Failed to activate strategy {}", strategy.getId(), ex);
            tradingStrategyService.updateToErrorAndLogException(strategy, ex);
        }
    }

}
