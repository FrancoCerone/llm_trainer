package com.cosmicdeflation.cryptogenerator.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "SIMULATION")
public class Simulation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", unique = true)
    private Integer id;

    @Column(name = "NAME", nullable = false)
    private String name;

    @OneToMany
    @JoinTable(
            name = "simulation_tradingstrategy",
            joinColumns = @JoinColumn(name = "simulation_id"),
            inverseJoinColumns = @JoinColumn(name = "trading_strategy_id")
    )
    private List<TradingStrategy> tradingStrategies;


}
