package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.client.ImportRequestServiceClient;
import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.UpdateStrategyRequest;
import com.cosmicdeflation.cryptogenerator.entity.SimulationTradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exception.ImportRequestServiceException;
import com.cosmicdeflation.cryptogenerator.exception.StrategyLinkedToSimulationsException;
import com.cosmicdeflation.cryptogenerator.factory.TradingStrategyFactory;
import com.cosmicdeflation.cryptogenerator.rabbit.AmqpService;
import com.cosmicdeflation.cryptogenerator.repository.IterationProfitAndLossRepository;
import com.cosmicdeflation.cryptogenerator.repository.TradingStrategyRepository;
import com.cosmicdeflation.cryptogenerator.service.*;
import com.cosmicdeflation.cryptogenerator.specification.TradingStrategyFilterCriteria;
import com.cosmicdeflation.cryptogenerator.specification.TradingStrategySpecification;
import com.cosmicdeflation.cryptogenerator.utils.IntervalUtils;
import com.cosmicdeflation.cryptogenerator.utils.RealTimeUtil;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Date;
import java.util.List;

@Service
@Transactional
@Log4j2
public class TradingStrategyServiceImpl implements TradingStrategyService, ApplicationEventPublisherAware {

    @Autowired
    private ImportRequestServiceClient importRequestServiceClient;
    @Autowired
    private StrategyRequestValidatorService requestValidator;

    @Autowired
    private TradingStrategyRepository tradingStrategyRepository;

    @Autowired
    private ResourceAccessService resourceAccessService;

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    AmqpService amqpService;

    @Autowired
    SimulationTradingStrategyService simulationTradingStrategyService;


    private ApplicationEventPublisher eventPublisher;
    @Autowired
    private IterationService iterationService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private TradeService tradeService;
    @Autowired
    private GridService gridService;
    @Autowired
    private IterationProfitAndLossRepository iterationProfitAndLossRepository;
    @Autowired
    private CandleStickService candleStickService;
    @Autowired
    private RealTimeUtil realTimeUtil;

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.eventPublisher = applicationEventPublisher;
    }

    @Override
    public TradingStrategy createTradingStrategy(CreateStrategyRequest request) throws StrategyValidationException {
        User user = authenticationService.getAuthenticatedUser();
        requestValidator.validate(request);
        TradingStrategy tradingStrategy = TradingStrategyFactory.create(request);
        tradingStrategy.setUser(user);
        TradingStrategy savedTradingStrategy = tradingStrategyRepository.save(tradingStrategy);
        log.info("Created Strategy: '" + savedTradingStrategy.getName() + "' with id:" + savedTradingStrategy.getId());
        StrategyTransactionCompletedEvent transactionCompletedEvent = new StrategyTransactionCompletedEvent(this, savedTradingStrategy);
        eventPublisher.publishEvent(transactionCompletedEvent);
        return savedTradingStrategy;
    }


    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTransactionCommit(StrategyTransactionCompletedEvent event) {
        // If is a strategy in the past we try to populate 'candlestick' table
        TradingStrategy tradingStrategy = event.getTradingStrategy();
        try {

            NormalizationRule normalizationRule = candleStickService.getNormalizationRule(
                    Exchange.valueOf(tradingStrategy.getExchange()),
                    Market.valueOf(tradingStrategy.getMarket()),
                    tradingStrategy.getIntervalType());
            Date normalizedNow = IntervalUtils.normalizeDateByIntervalType(normalizationRule, realTimeUtil.getActualTime(), tradingStrategy.getIntervalType());

            if (normalizedNow.compareTo(tradingStrategy.getStartDate()) > 0 && tradingStrategy.isSimulation()) {
                importRequestServiceClient.runCandlestickImport(tradingStrategy);
            } else {
                IterationDto iterationDto = IterationDto.builder().strategyId(tradingStrategy.getId()).build();
                amqpService.convertAndSendToListenerQueue(iterationDto);
            }
        } catch (ImportRequestServiceException e) {
            log.error("Error during import candlestick for strategy: " + tradingStrategy + " with message:" + e.getMessage());
            updateToErrorAndLogException(tradingStrategy, e);
        } catch (AssetServiceException e) {
            log.error("Error during normalization date for strategy: " + tradingStrategy + " with message:" + e.getMessage());
            updateToErrorAndLogException(tradingStrategy, e);
        }

    }


    @Override
    public Page<TradingStrategyDto> getStrategiesForAuthenticatedUser(TradingStrategyFilterCriteria filterCriteria, Pageable pageable) {
        User authenticatedUser = authenticationService.getAuthenticatedUser();
        filterCriteria.setUser(authenticatedUser);
        Specification<TradingStrategy> specification = TradingStrategySpecification.build(filterCriteria);
        Page<TradingStrategy> strategies = tradingStrategyRepository.findAll(specification, pageable);
        return strategies.map(TradingStrategyFactory::create);
    }

    @Override
    public TradingStrategyDto update(Integer id, UpdateStrategyRequest request) {
        TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(id);
        tradingStrategy = TradingStrategyFactory.create(tradingStrategy, request);
        return TradingStrategyFactory.create(tradingStrategyRepository.save(tradingStrategy));
    }

    @Override
    public TradingStrategyDto update(Integer id, TradingStrategy tradingStrategy) {
        resourceAccessService.getTradingStrategy(id);
        return TradingStrategyFactory.create(tradingStrategyRepository.save(tradingStrategy));
    }

    @Override
    public Integer deleteIterationData(Integer strategyId) {
        return iterationService.deleteAllByStrategy(resourceAccessService.getTradingStrategy(strategyId));
    }

    @Override
    public void deleteStrategy(Integer id, boolean force) {
        TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(id);

        // Trova simulazioni collegate alla strategia
        List<SimulationTradingStrategy> simulations = simulationTradingStrategyService.findByTradingStrategyId(id);
        if (!simulations.isEmpty() && !force) {
            // Se ci sono simulazioni collegate e `force` non è true, blocca
            List<SimulationDto> simulationDTOs = simulations.stream()
                    .map(simulation -> new SimulationDto(simulation.getSimulationId(), simulation.getSimulation().getName()))
                    .toList();
            StrategyDeletionBlockDTO dto = new StrategyDeletionBlockDTO(
                    tradingStrategy.getId(),
                    tradingStrategy.getName(),
                    simulationDTOs
            );
            throw new StrategyLinkedToSimulationsException(dto);
        }

        // Gestione della cancellazione in caso di tipo GRID
        if (tradingStrategy.getType().equals(TradingStrategy.Type.GRID)) {
            gridService.deleteByStrategy(tradingStrategy);
        }

        // Elimina dati e simulazioni collegate
        simulationTradingStrategyService.deleteByTradingStrategyId(id);
        tradeService.deleteAllByStrategy(tradingStrategy);
        orderService.deleteAllByStreategy(tradingStrategy);
        iterationProfitAndLossRepository.deleteAllByTradingStrategy(tradingStrategy);
        deleteIterationData(id);

        // Elimina la strategia
        tradingStrategyRepository.delete(tradingStrategy);
    }

    @Override
    public void updateToErrorAndLogException(TradingStrategy strategy, Exception e) {
        strategy.setStatus(TradingStrategy.Status.IN_ERROR);
        iterationService.logExceptionErrorOnIteration(strategy, e);
        tradingStrategyRepository.save(strategy);
    }

    @Override
    public List<TradingStrategy> findBySpecification(Specification<TradingStrategy> specification) {
        return tradingStrategyRepository.findAll(specification);
    }


    @Override
    public TradingStrategyDto get(Integer id) {
        TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(id);
        return TradingStrategyFactory.create(tradingStrategy);
    }

    public class StrategyTransactionCompletedEvent extends ApplicationEvent {

        private final TradingStrategy strategy;

        public StrategyTransactionCompletedEvent(Object source, TradingStrategy strategy) {
            super(source);
            this.strategy = strategy;
        }

        public TradingStrategy getTradingStrategy() {
            return strategy;
        }


    }

}
