package com.cosmicdeflation.cryptogenerator.listener;

import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.IterationDto;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.dto.NormalizationRule;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exception.IterationException;
import com.cosmicdeflation.cryptogenerator.exception.TradingStrategyNotFoundException;
import com.cosmicdeflation.cryptogenerator.executor.IterationExecutor;
import com.cosmicdeflation.cryptogenerator.factory.IterationExecutorFactory;
import com.cosmicdeflation.cryptogenerator.service.*;
import com.cosmicdeflation.cryptogenerator.utils.IntervalUtils;
import com.cosmicdeflation.cryptogenerator.utils.RealTimeUtil;
import lombok.extern.log4j.Log4j2;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Date;
import java.util.Optional;

@Component
@Log4j2
public class IterationListener implements ApplicationEventPublisherAware {

    private final Logger logger = LoggerFactory.getLogger(IterationListener.class);

    @Autowired
    private IterationQueueService iterationQueueService;

    @Autowired
    private ProfitAndLossQueueService profitAndLossQueueService;

    @Autowired
    IterationExecutorFactory iterationExecutorFactory;

    @Autowired
    RealTimeUtil realTimeUtil;

    @Autowired
    IterationService iterationService;


    @Autowired
    TradingStrategyService tradingStrategyService;

    @Autowired
    ResourceAccessService unauthenticatedResourceAccessService;

    @Autowired
    private CandleStickService candleStickService;

    private ApplicationEventPublisher eventPublisher;

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.eventPublisher = applicationEventPublisher;
    }


    @RabbitListener(queues = "${rabbitmq.queue.iteration.name}")
    @Transactional
    public void receiveMessageFromIterationQueue(IterationDto iteration) {

        try {
            TradingStrategy tradingStrategy = unauthenticatedResourceAccessService.getTradingStrategy(iteration.getStrategyId());
            Date dateOfNextIteration = iterationService.getDateOfNextIteration(tradingStrategy);
            NormalizationRule normalizationRule = candleStickService.getNormalizationRule(
                    Exchange.valueOf(tradingStrategy.getExchange()),
                    Market.valueOf(tradingStrategy.getMarket()),
                    tradingStrategy.getIntervalType());

            Date normalizedNow = IntervalUtils.normalizeDateByIntervalType(normalizationRule, realTimeUtil.getActualTime(), tradingStrategy.getIntervalType());
            if (dateOfNextIteration.compareTo(normalizedNow) <= 0) {
                IterationExecutor iterationExecutor = iterationExecutorFactory.getExecutorByType(tradingStrategy.getType());
                StrategyIteration strategyIteration = iterationExecutor.execute(tradingStrategy, dateOfNextIteration);
                final TradingStrategy saveTradingStrategy = unauthenticatedResourceAccessService.getTradingStrategy(iteration.getStrategyId());

                Optional<StrategyIteration> strategyIterationOpt = strategyIteration == null ? Optional.empty() : Optional.of(strategyIteration);
                TransactionCompletedEvent transactionCompletedEvent = new TransactionCompletedEvent(this, saveTradingStrategy, strategyIterationOpt);

                eventPublisher.publishEvent(transactionCompletedEvent);
            } else {
                // la strategia ancora non può essere eseguita
                // la rispediamo nella temporizzata
                iterationQueueService.rescheduleDueToFutureExecutionTime(iteration);
            }
        } catch (TradingStrategyNotFoundException e) {
            logger.error("Received a message to manage a strategy but not found, idStrategy={}", iteration.getStrategyId(), e);
        } catch (IterationException|AssetServiceException e) {
            logger.error("Iteration Exception for strategy: {}", iteration.getStrategyId(), e);
            logErrorOnIteration(iteration, e);
        }
    }

    private void logErrorOnIteration(IterationDto iteration, Exception e) {
        TradingStrategy tradingStrategy = unauthenticatedResourceAccessService.getTradingStrategy(iteration.getStrategyId());
        tradingStrategy.setStatus(TradingStrategy.Status.IN_ERROR);
        tradingStrategyService.update(iteration.getStrategyId(), tradingStrategy);
        iterationService.logExceptionErrorOnIteration(tradingStrategy, e);
    }


    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTransactionCommit(TransactionCompletedEvent event) {
        TradingStrategy tradingStrategy = event.getTradingStrategy();
        Optional<StrategyIteration> strategyIteration = event.getStrategyIteration();
        sendMessageOnQueues(tradingStrategy, strategyIteration);
    }


    private void sendMessageOnQueues(TradingStrategy tradingStrategy, Optional<StrategyIteration> strategyIteration) {
        IntervalType intervalType = tradingStrategy.getIntervalType();
        // Execution of next iteration
        iterationQueueService.send(tradingStrategy, strategyIteration, intervalType);
        // Excution of next profit and loss
        profitAndLossQueueService.send(tradingStrategy, strategyIteration);
    }


    public class TransactionCompletedEvent extends ApplicationEvent {

        private final TradingStrategy tradingStrategy;
        private final Optional<StrategyIteration> strategyIteration;

        public TransactionCompletedEvent(Object source, TradingStrategy tradingStrategy, Optional<StrategyIteration> strategyIteration) {
            super(source);
            this.tradingStrategy = tradingStrategy;
            this.strategyIteration = strategyIteration;
        }

        public TradingStrategy getTradingStrategy() {
            return tradingStrategy;
        }

        public Optional<StrategyIteration> getStrategyIteration() {
            return strategyIteration;
        }
    }
}

