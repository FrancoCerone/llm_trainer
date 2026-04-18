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
@Table(name = "SIMULATION_STRATEGY")
public class SimulationStrategy {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "ID", unique = true)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "SIMULATION_ID", nullable = false)
  private Simulation simulation;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "STRATEGY_ID", nullable = false)
  private TradingStrategy strategy;

  @Override
  public String toString() {
    return "SimulationStrategy{" +
            "id=" + id +
            ", strategyName='" + strategy.getName() + '\'' +
            '}';
  }

}
