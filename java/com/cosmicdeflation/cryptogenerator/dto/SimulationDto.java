package com.cosmicdeflation.cryptogenerator.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@NoArgsConstructor
@SuperBuilder
public class SimulationDto {

    Integer id;

    String name;

    List<TradingStrategyDto> strategies;

    public SimulationDto(Integer simulationId, String name) {
        this.id = simulationId;
        this.name = name;
    }
}
