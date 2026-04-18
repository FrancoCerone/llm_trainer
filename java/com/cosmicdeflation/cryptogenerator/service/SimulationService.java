package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.UpdateStrategyRequest;
import com.cosmicdeflation.cryptogenerator.exception.SimulationNotFoundException;

import java.util.List;

public interface SimulationService {

    SimulationDto createSimulation(CreateSimulationRequest createSimulationRequest);


    SimulationDto getSimulationById(Integer id) throws SimulationNotFoundException;

    List<SimulationDto> getAllSimulations();

    void deleteSimulation(Integer id);

    Integer deleteStrategiesIterationData(Integer id);

    SimulationDto updateStrategies(Integer id, UpdateStrategyRequest request);

    SimulationDto addStrategiesToSimulation(Integer simulationId, StrategyIdListRequest request);

    SimulationDto mergeSimulationsIntoExisting(Integer targetSimulationId, MergeSimulationsIntoExistingRequest request);

    SimulationDto mergeSimulationsIntoNew(MergeSimulationsIntoNewRequest request);

    SimulationDto createSimulationFromStrategies(CreateSimulationFromStrategiesRequest request);

    SimulationDto removeStrategy(Integer simulationId, StrategyIdListRequest request);
}
