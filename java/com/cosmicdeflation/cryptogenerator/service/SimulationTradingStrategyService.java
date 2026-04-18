package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.entity.SimulationTradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.SimulationTradingStrategyId;

import java.util.List;
import java.util.Optional;

public interface SimulationTradingStrategyService {

    /**
     * Crea una nuova associazione tra simulazione e trading strategy
     */
    SimulationTradingStrategy create(Integer simulationId, Integer tradingStrategyId);

    /**
     * Trova un'associazione per ID composito
     */
    Optional<SimulationTradingStrategy> findById(SimulationTradingStrategyId id);

    /**
     * Trova un'associazione per simulationId e tradingStrategyId
     */
    Optional<SimulationTradingStrategy> findByIds(Integer simulationId, Integer tradingStrategyId);

    /**
     * Trova tutte le associazioni
     */
    List<SimulationTradingStrategy> findAll();

    /**
     * Trova tutte le associazioni per una simulazione specifica
     */
    List<SimulationTradingStrategy> findBySimulationId(Integer simulationId);

    /**
     * Trova tutte le associazioni per una trading strategy specifica
     */
    List<SimulationTradingStrategy> findByTradingStrategyId(Integer tradingStrategyId);

    /**
     * Verifica se esiste un'associazione
     */
    boolean existsByIds(Integer simulationId, Integer tradingStrategyId);

    /**
     * Elimina un'associazione per ID composito
     */
    void deleteById(SimulationTradingStrategyId id);

    /**
     * Elimina un'associazione per simulationId e tradingStrategyId
     */
    void deleteByIds(Integer simulationId, Integer tradingStrategyId);

    /**
     * Elimina tutte le associazioni per una simulazione
     */
    void deleteBySimulationId(Integer simulationId);

    /**
     * Elimina tutte le associazioni per una trading strategy
     */
    void deleteByTradingStrategyId(Integer tradingStrategyId);

    /**
     * Conta le trading strategies associate a una simulazione
     */
    long countTradingStrategiesBySimulationId(Integer simulationId);

    /**
     * Conta le simulazioni associate a una trading strategy
     */
    long countSimulationsByTradingStrategyId(Integer tradingStrategyId);
}