package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.UpdateStrategyRequest;
import com.cosmicdeflation.cryptogenerator.entity.MultistategyPayload;
import com.cosmicdeflation.cryptogenerator.entity.Simulation;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.BadRequestException;
import com.cosmicdeflation.cryptogenerator.exception.SimulationNotFoundException;
import com.cosmicdeflation.cryptogenerator.factory.SimulationFactory;
import com.cosmicdeflation.cryptogenerator.factory.TradingStrategyFactory;
import com.cosmicdeflation.cryptogenerator.repository.MultistrategyPayloadRepository;
import com.cosmicdeflation.cryptogenerator.repository.SimulationRepository;
import com.cosmicdeflation.cryptogenerator.repository.TradingStrategyRepository;
import com.cosmicdeflation.cryptogenerator.service.SimulationService;
import com.cosmicdeflation.cryptogenerator.service.TradingStrategyService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;


@Service
@RequiredArgsConstructor
public class SimulationServiceImpl implements SimulationService {

    private final SimulationRepository simulationRepository;
    private final TradingStrategyService strategyService;
    private final TradingStrategyRepository tradingStrategyRepository;
    private final MultistrategyPayloadRepository simulationPayloadRepository;


    public SimulationDto createSimulation(CreateSimulationRequest createSimulationRequest) {
        validate(createSimulationRequest);
        Simulation simulation = SimulationFactory.generateSimulation(createSimulationRequest);
        Simulation savedSimulation = saveSimulation(simulation);
        MultistategyPayload payload = MultistategyPayload.builder()
                .payloadSeed(toJson(createSimulationRequest)).simulation(savedSimulation).build();
        simulationPayloadRepository.save(payload);
        return SimulationFactory.convertToDto(savedSimulation);
    }

    public static String toJson(CreateSimulationRequest request) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.writeValueAsString(request);
        } catch (JsonProcessingException e) {
            throw new BadRequestException("Error during request deserialization!", e);
        }
    }


    private Simulation saveSimulation(Simulation simulation) {
        List<TradingStrategy> strategies = simulation.getTradingStrategies();
        List<CreateStrategyRequest> strategyRequest = strategies.stream().map(TradingStrategyFactory::convert).toList();

        List<TradingStrategy> tradingStrategyList = strategyRequest.stream().map(strategyService::createTradingStrategy).toList();
        tradingStrategyList = overrideStrategyName(tradingStrategyList);
        simulation.setTradingStrategies(tradingStrategyList);

        return simulationRepository.save(simulation);
    }

    private List<TradingStrategy> overrideStrategyName(List<TradingStrategy> tradingStrategyList) {
        return tradingStrategyList.stream()
                .map(s -> {
                    s.setName(s.getName() + " [ID:" + s.getId() + "]");
                    strategyService.update(s.getId(), s);
                    return s;
                })
                .toList();
    }

    public SimulationDto getSimulationById(Integer simulationId) {
        Simulation simulation = simulationRepository.findById(simulationId).orElseThrow(() -> new SimulationNotFoundException(simulationId));
        return SimulationFactory.convertToDto(simulation);
    }

    public List<SimulationDto> getAllSimulations() {
        return simulationRepository.findAll()
                .stream()
                .map(SimulationFactory::convertToDto)
                .toList();
    }


    public void deleteSimulation(Integer id) {
        Simulation simulation = simulationRepository.findById(id)
                .orElseThrow(() -> new SimulationNotFoundException(id));
        simulation.getTradingStrategies().clear();
        simulationPayloadRepository.deleteBySimulationId(id);
        simulationRepository.delete(simulation);
        simulation.getTradingStrategies().forEach(t -> strategyService.deleteStrategy(t.getId(), true));
    }

    @Override
    public SimulationDto updateStrategies(Integer id, UpdateStrategyRequest request) {
        // Trova la simulazione o lancia un'eccezione se non esiste
        Simulation simulation = simulationRepository.findById(id)
                .orElseThrow(() -> new SimulationNotFoundException(id));
        simulation.getTradingStrategies().forEach(strategy -> strategyService.update(strategy.getId(), request));
        return SimulationFactory.convertToDto(simulationRepository.getById(id));
    }


    @Override
    public Integer deleteStrategiesIterationData(Integer id) {
        // Trova la simulazione o lancia un'eccezione se non esiste
        Simulation simulation = simulationRepository.findById(id)
                .orElseThrow(() -> new SimulationNotFoundException(id));

        // Calcola e restituisci la somma delle iterazioni cancellate
        return simulation.getTradingStrategies().stream()
                .mapToInt(strategy -> strategyService.deleteIterationData(strategy.getId()))
                .sum();
    }

    public void validate(CreateSimulationRequest createSimulationRequest) {
        Class<?> clazz = createSimulationRequest.getClass();
        Field[] fields = clazz.getDeclaredFields();

        for (Field field : fields) {
            String errorMessage = field.getName() + " cannot be null";
            try {
                field.setAccessible(true);
                Object value = field.get(createSimulationRequest);
                Objects.requireNonNull(value, errorMessage);
            } catch (IllegalAccessException e) {
                throw new IllegalArgumentException(errorMessage, e);
            } catch (NullPointerException np) {
                throw new IllegalArgumentException(errorMessage);
            }
        }
    }


    @Override
    public SimulationDto addStrategiesToSimulation(Integer simulationId, StrategyIdListRequest request) {
        // 1) Recupera la simulazione
        Simulation simulation = simulationRepository.findById(simulationId)
                .orElseThrow(() -> new SimulationNotFoundException(simulationId));

        // 2) Recupera le strategie dal DB
        //    In Java 22 il findAllById restituisce un Iterable, da convertire in list:
        Iterable<TradingStrategy> iterable = tradingStrategyRepository.findAllById(request.getStrategyIds());
        List<TradingStrategy> strategiesToAdd = StreamSupport
                .stream(iterable.spliterator(), false)
                .collect(Collectors.toList());

        // 3) Verifica che la dimensione corrisponda
        if (strategiesToAdd.size() != request.getStrategyIds().size()) {
            throw new IllegalArgumentException("Some strategy IDs do not exist in the database");
        }

        // 4) Evita duplicati (se la simulazione li ha già)
        Set<Integer> alreadyPresentIds = simulation.getTradingStrategies()
                .stream()
                .map(TradingStrategy::getId)
                .collect(Collectors.toSet());

        List<TradingStrategy> filtered = strategiesToAdd.stream()
                .filter(s -> !alreadyPresentIds.contains(s.getId()))
                .collect(Collectors.toList());

        // 5) Aggiunge solo quelle non presenti
        simulation.getTradingStrategies().addAll(filtered);

        // 6) Salva e restituisce
        Simulation saved = simulationRepository.save(simulation);
        return SimulationFactory.convertToDto(saved);
    }

    @Override
    public SimulationDto mergeSimulationsIntoExisting(Integer targetSimulationId, MergeSimulationsIntoExistingRequest request) {
        // 1) Recupera la simulazione target
        Simulation target = simulationRepository.findById(targetSimulationId)
                .orElseThrow(() -> new SimulationNotFoundException(targetSimulationId));

        // 2) Per ogni simId sorgente, recupera la simulazione e le sue strategie
        List<TradingStrategy> collectedStrategies = new ArrayList<>();
        for (Integer sourceSimId : request.getSourceSimulationIds()) {
            Simulation source = simulationRepository.findById(sourceSimId)
                    .orElseThrow(() -> new SimulationNotFoundException(sourceSimId));

            collectedStrategies.addAll(source.getTradingStrategies());
        }

        // 3) Eliminiamo duplicati di ID nelle "nuove" strategie
        //    + attenzione a eventuali strategie già presenti nel target
        Set<Integer> targetExistingIds = target.getTradingStrategies()
                .stream()
                .map(TradingStrategy::getId)
                .collect(Collectors.toSet());

        List<TradingStrategy> uniqueNewOnes = collectedStrategies.stream()
                .filter(s -> !targetExistingIds.contains(s.getId()))
                .distinct()  // elimina duplicati se la stessa strategia appare in diverse sim
                .collect(Collectors.toList());

        // 4) Aggiunge le strategie al target
        target.getTradingStrategies().addAll(uniqueNewOnes);

        // 5) Salva
        Simulation saved = simulationRepository.save(target);
        return SimulationFactory.convertToDto(saved);
    }

    @Override
    public SimulationDto mergeSimulationsIntoNew(MergeSimulationsIntoNewRequest request) {
        // 1) Controllo input: nome simulazione, lista ID simulazioni
        if (request.getSimulationName() == null || request.getSimulationName().isEmpty()) {
            throw new IllegalArgumentException("simulationName cannot be null or empty");
        }
        if (request.getSourceSimulationIds() == null || request.getSourceSimulationIds().isEmpty()) {
            throw new IllegalArgumentException("sourceSimulationIds cannot be null or empty");
        }

        // 2) Recuperiamo tutte le strategie dalle simulazioni sorgenti
        List<TradingStrategy> combinedStrategies = new ArrayList<>();
        for (Integer simId : request.getSourceSimulationIds()) {
            Simulation source = simulationRepository.findById(simId)
                    .orElseThrow(() -> new SimulationNotFoundException(simId));
            combinedStrategies.addAll(source.getTradingStrategies());
        }

        // 3) Elimina duplicati
        Map<Integer, TradingStrategy> byId = new HashMap<>();
        for (TradingStrategy ts : combinedStrategies) {
            byId.put(ts.getId(), ts);
        }
        List<TradingStrategy> uniqueStrategies = new ArrayList<>(byId.values());

        // 4) Crea la nuova Simulation e assegna il nome
        Simulation newSimulation = new Simulation();
        newSimulation.setName(request.getSimulationName());
        newSimulation.setTradingStrategies(uniqueStrategies);

        // 5) Salva e restituisce
        Simulation saved = simulationRepository.save(newSimulation);
        return SimulationFactory.convertToDto(saved);
    }


    @Override
    public SimulationDto createSimulationFromStrategies(CreateSimulationFromStrategiesRequest request) {
        // 1) Validazioni base
        if (request.getSimulationName() == null || request.getSimulationName().isBlank()) {
            throw new IllegalArgumentException("simulationName cannot be null or empty");
        }
        if (request.getStrategyIds() == null || request.getStrategyIds().isEmpty()) {
            throw new IllegalArgumentException("strategyIds cannot be null or empty");
        }

        // 2) Recupero strategie
        Iterable<TradingStrategy> iterable = tradingStrategyRepository.findAllById(request.getStrategyIds());
        List<TradingStrategy> strategyList = StreamSupport
                .stream(iterable.spliterator(), false)
                .collect(Collectors.toList());

        // 3) Verifica corrispondenza
        if (strategyList.size() != request.getStrategyIds().size()) {
            throw new IllegalArgumentException("Some strategy IDs do not exist");
        }

        // 4) Elimina duplicati, se necessario
        // (In genere se la query trova tutti gli ID, i duplicati potrebbero essere già gestiti
        //  ma se vuoi essere certo, puoi farlo in modo simile a:
        Map<Integer, TradingStrategy> byId = new HashMap<>();
        for (TradingStrategy ts : strategyList) {
            byId.put(ts.getId(), ts);
        }
        List<TradingStrategy> uniqueStrategies = new ArrayList<>(byId.values());

        // 5) Crea simulazione
        Simulation newSimulation = new Simulation();
        newSimulation.setName(request.getSimulationName());
        newSimulation.setTradingStrategies(uniqueStrategies);

        // 6) Salva
        Simulation saved = simulationRepository.save(newSimulation);

        // 7) Converti in DTO
        return SimulationFactory.convertToDto(saved);
    }

    @Override
    public SimulationDto removeStrategy(Integer simulationId, StrategyIdListRequest request) {
        Simulation simulation = simulationRepository.findById(simulationId)
                .orElseThrow(() -> new SimulationNotFoundException(simulationId));
        request.getStrategyIds().forEach(id -> {
            List<TradingStrategy> strategyList = simulation.getTradingStrategies()
                    .stream().filter(st -> st.getId() != id).collect(Collectors.toList());
            simulation.setTradingStrategies(strategyList);
        });
        return SimulationFactory.convertToDto(simulationRepository.save(simulation));

    }


}
