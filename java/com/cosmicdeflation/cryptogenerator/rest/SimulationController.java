package com.cosmicdeflation.cryptogenerator.rest;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.exception.SimulationNotFoundException;
import com.cosmicdeflation.cryptogenerator.service.SimulationService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/simulation")
@RequiredArgsConstructor
@Transactional
public class SimulationController {

    private final SimulationService simulationService;

    @PostMapping("/")
    public Integer createSimulation(@RequestBody CreateSimulationRequest createSimulationRequest) {
        return simulationService.createSimulation(createSimulationRequest).getId();
    }

//    @PatchMapping(value = "/{id}/strategies")
//    public SimulationDto update(@PathVariable Integer id, @RequestBody UpdateStrategyRequest request) {
//        return simulationService.updateStrategies(id, request);
//    }

    @GetMapping(value = "/{id}")
    public SimulationDto getSimulation(@PathVariable Integer id) throws SimulationNotFoundException {
        return simulationService.getSimulationById(id);
    }

    @GetMapping("/")
    public List<SimulationDto> getAllSimulations() {
        return simulationService.getAllSimulations();
    }

    @DeleteMapping(value = "/{id}")
    public void deleteSimulationById(@PathVariable Integer id) throws SimulationNotFoundException {
        simulationService.deleteSimulation(id);
    }

    @DeleteMapping(value = "/{id}/strategies-iterations")
    public Integer deleteStrategiesIterationData(@PathVariable Integer id) throws SimulationNotFoundException {
        return simulationService.deleteStrategiesIterationData(id);
    }

    /**
     * A) Aggiungere una lista di strategie a una simulazione esistente
     */
    @PatchMapping("/{simulationId}/strategies")
    public SimulationDto addStrategiesToSimulation(
            @PathVariable Integer simulationId,
            @RequestBody StrategyIdListRequest request
    ) {
        return simulationService.addStrategiesToSimulation(simulationId, request);
    }

    /**
     * B) Unire le strategie di più simulazioni sorgenti
     * in una simulazione esistente (target)
     */
    @PatchMapping("/{simulationId}/merge-from-simulations")
    public SimulationDto mergeStrategiesIntoExistingSimulation(
            @PathVariable("simulationId") Integer targetSimulationId,
            @RequestBody MergeSimulationsIntoExistingRequest request
    ) {
        return simulationService.mergeSimulationsIntoExisting(targetSimulationId, request);
    }

    /**
     * C) Creare una nuova simulazione unendo
     * le strategie di più simulazioni
     */
    @PostMapping("/merge")
    public SimulationDto mergeSimulationsIntoNewSimulation(
            @RequestBody MergeSimulationsIntoNewRequest request
    ) {
        return simulationService.mergeSimulationsIntoNew(request);
    }

    @PostMapping("/create-from-strategies")
    public SimulationDto createSimulationFromStrategies(
            @RequestBody CreateSimulationFromStrategiesRequest request
    ) {
        return simulationService.createSimulationFromStrategies(request);
    }

    @PatchMapping("/{simulationId}/remove-strategies")
    public SimulationDto removeStrategiesToSimulation(
            @PathVariable("simulationId") Integer simulationId,
            @RequestBody StrategyIdListRequest request
    ) {
        return simulationService.removeStrategy(simulationId, request);
    }

}
