package com.cosmicdeflation.cryptogenerator.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SimulationTradingStrategyId implements Serializable {

    private Integer simulationId;
    private Integer tradingStrategyId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SimulationTradingStrategyId that = (SimulationTradingStrategyId) o;
        return Objects.equals(simulationId, that.simulationId) &&
                Objects.equals(tradingStrategyId, that.tradingStrategyId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(simulationId, tradingStrategyId);
    }
}