package com.cosmicdeflation.cryptogenerator.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "SIMULATION_TRADINGSTRATEGY")
@IdClass(SimulationTradingStrategyId.class)
public class SimulationTradingStrategy {

    @Id
    @Column(name = "SIMULATION_ID")
    private Integer simulationId;

    @Id
    @Column(name = "TRADING_STRATEGY_ID")
    private Integer tradingStrategyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SIMULATION_ID", insertable = false, updatable = false)
    private Simulation simulation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TRADING_STRATEGY_ID", insertable = false, updatable = false)
    private TradingStrategy tradingStrategy;

    @Override
    public String toString() {
        return "SimulationTradingStrategy{" +
                "simulationId=" + simulationId +
                ", tradingStrategyId=" + tradingStrategyId +
                '}';
    }
}