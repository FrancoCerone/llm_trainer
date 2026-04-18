package com.cosmicdeflation.cryptogenerator.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StrategyDeletionBlockDTO {
    private Integer strategyId;
    private String strategyName;
    private List<SimulationDto> simulations;
}
