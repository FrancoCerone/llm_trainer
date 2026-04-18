package com.cosmicdeflation.cryptogenerator.factory;

import com.cosmicdeflation.cryptogenerator.dto.StrategyIterationDto;
import com.cosmicdeflation.cryptogenerator.dto.StrategyIterationLogDto;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIterationLog;

import java.util.List;
import java.util.stream.Collectors;

public class StrategyIterationFactory {

    private StrategyIterationFactory() {
    }

    public static StrategyIterationDto create(StrategyIteration entity) {
        List<StrategyIterationLogDto> logDtos = entity.getStrategyIterationLogList() != null 
            ? entity.getStrategyIterationLogList().stream()
                .map(StrategyIterationFactory::createLogDto)
                .collect(Collectors.toList())
            : List.of();

        return StrategyIterationDto.builder()
                .id(entity.getId())
                .iterationIndex(entity.getIterationIndex())
                .strategyId(entity.getTradingStrategy().getId())
                .status(entity.getStatus())
                .timeOfIteration(entity.getTimeOfIteration())
                .executionTime(entity.getExecutionTime())
                .rowDate(entity.getRowDate())
                .lastUpdate(entity.getLastUpdate())
                .iterationLogs(logDtos)
                .build();
    }

    public static StrategyIterationLogDto createLogDto(StrategyIterationLog entity) {
        return StrategyIterationLogDto.builder()
                .id(entity.getId())
                .additionalData(entity.getAdditionalData())
                .operationDone(entity.getOperationDone())
                .logMessage(entity.getLogMessage())
                .rowDate(entity.getRowDate())
                .lastUpdate(entity.getLastUpdate())
                .build();
    }
}