package com.cosmicdeflation.cryptogenerator.repository;

import com.cosmicdeflation.cryptogenerator.entity.SimulationTradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.SimulationTradingStrategyId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SimulationTradingStrategyRepository extends JpaRepository<SimulationTradingStrategy, SimulationTradingStrategyId> {

    /**
     * Trova tutte le associazioni per una simulazione specifica
     */
    List<SimulationTradingStrategy> findBySimulationId(Integer simulationId);

    /**
     * Trova tutte le associazioni per una trading strategy specifica
     */
    List<SimulationTradingStrategy> findByTradingStrategyId(Integer tradingStrategyId);

    /**
     * Verifica se esiste un'associazione specifica
     */
    boolean existsBySimulationIdAndTradingStrategyId(Integer simulationId, Integer tradingStrategyId);

    /**
     * Elimina tutte le associazioni per una simulazione specifica
     */
    void deleteBySimulationId(Integer simulationId);

    /**
     * Elimina tutte le associazioni per una trading strategy specifica
     */
    void deleteByTradingStrategyId(Integer tradingStrategyId);

    /**
     * Conta le trading strategies associate a una simulazione
     */
    @Query("SELECT COUNT(sts) FROM SimulationTradingStrategy sts WHERE sts.simulationId = :simulationId")
    long countTradingStrategiesBySimulationId(@Param("simulationId") Integer simulationId);

    /**
     * Conta le simulazioni associate a una trading strategy
     */
    @Query("SELECT COUNT(sts) FROM SimulationTradingStrategy sts WHERE sts.tradingStrategyId = :tradingStrategyId")
    long countSimulationsByTradingStrategyId(@Param("tradingStrategyId") Integer tradingStrategyId);
}