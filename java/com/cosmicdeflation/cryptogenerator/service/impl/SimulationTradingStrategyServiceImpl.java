package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.entity.SimulationTradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.SimulationTradingStrategyId;
import com.cosmicdeflation.cryptogenerator.repository.SimulationTradingStrategyRepository;
import com.cosmicdeflation.cryptogenerator.service.SimulationTradingStrategyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
@Log4j2
public class SimulationTradingStrategyServiceImpl implements SimulationTradingStrategyService {

    private final SimulationTradingStrategyRepository repository;

    @Override
    public SimulationTradingStrategy create(Integer simulationId, Integer tradingStrategyId) {
        log.info("Creating association between simulation {} and trading strategy {}", simulationId, tradingStrategyId);

        // Verifica se l'associazione esiste già
        if (repository.existsBySimulationIdAndTradingStrategyId(simulationId, tradingStrategyId)) {
            log.warn("Association between simulation {} and trading strategy {} already exists", simulationId, tradingStrategyId);
            throw new IllegalArgumentException("Association already exists");
        }

        SimulationTradingStrategy association = SimulationTradingStrategy.builder()
                .simulationId(simulationId)
                .tradingStrategyId(tradingStrategyId)
                .build();

        SimulationTradingStrategy saved = repository.save(association);
        log.info("Successfully created association with ID: simulation={}, tradingStrategy={}",
                saved.getSimulationId(), saved.getTradingStrategyId());

        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SimulationTradingStrategy> findById(SimulationTradingStrategyId id) {
        log.debug("Finding association by composite ID: {}", id);
        return repository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SimulationTradingStrategy> findByIds(Integer simulationId, Integer tradingStrategyId) {
        log.debug("Finding association by simulationId {} and tradingStrategyId {}", simulationId, tradingStrategyId);
        SimulationTradingStrategyId id = new SimulationTradingStrategyId(simulationId, tradingStrategyId);
        return repository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SimulationTradingStrategy> findAll() {
        log.debug("Finding all associations");
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SimulationTradingStrategy> findBySimulationId(Integer simulationId) {
        log.debug("Finding associations by simulationId {}", simulationId);
        return repository.findBySimulationId(simulationId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SimulationTradingStrategy> findByTradingStrategyId(Integer tradingStrategyId) {
        log.debug("Finding associations by tradingStrategyId {}", tradingStrategyId);
        return repository.findByTradingStrategyId(tradingStrategyId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByIds(Integer simulationId, Integer tradingStrategyId) {
        log.debug("Checking if association exists for simulationId {} and tradingStrategyId {}", simulationId, tradingStrategyId);
        return repository.existsBySimulationIdAndTradingStrategyId(simulationId, tradingStrategyId);
    }

    @Override
    public void deleteById(SimulationTradingStrategyId id) {
        log.info("Deleting association with composite ID: {}", id);
        if (repository.existsById(id)) {
            repository.deleteById(id);
            log.info("Successfully deleted association with ID: {}", id);
        } else {
            log.warn("Association with ID {} not found for deletion", id);
            throw new IllegalArgumentException("Association not found");
        }
    }

    @Override
    public void deleteByIds(Integer simulationId, Integer tradingStrategyId) {
        log.info("Deleting association between simulation {} and trading strategy {}", simulationId, tradingStrategyId);
        SimulationTradingStrategyId id = new SimulationTradingStrategyId(simulationId, tradingStrategyId);
        deleteById(id);
    }

    @Override
    public void deleteBySimulationId(Integer simulationId) {
        log.info("Deleting all associations for simulationId {}", simulationId);
        long count = countTradingStrategiesBySimulationId(simulationId);
        repository.deleteBySimulationId(simulationId);
        log.info("Successfully deleted {} associations for simulationId {}", count, simulationId);
    }

    @Override
    public void deleteByTradingStrategyId(Integer tradingStrategyId) {
        log.info("Deleting all associations for tradingStrategyId {}", tradingStrategyId);
        long count = countSimulationsByTradingStrategyId(tradingStrategyId);
        repository.deleteByTradingStrategyId(tradingStrategyId);
        log.info("Successfully deleted {} associations for tradingStrategyId {}", count, tradingStrategyId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countTradingStrategiesBySimulationId(Integer simulationId) {
        log.debug("Counting trading strategies for simulationId {}", simulationId);
        return repository.countTradingStrategiesBySimulationId(simulationId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countSimulationsByTradingStrategyId(Integer tradingStrategyId) {
        log.debug("Counting simulations for tradingStrategyId {}", tradingStrategyId);
        return repository.countSimulationsByTradingStrategyId(tradingStrategyId);
    }
}
