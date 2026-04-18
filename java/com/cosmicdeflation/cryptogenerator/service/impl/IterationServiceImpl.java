package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration.IterationStatus;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIterationLog;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.ExceptionUtils;
import com.cosmicdeflation.cryptogenerator.exception.IterationException;
import com.cosmicdeflation.cryptogenerator.repository.StrategyIterationLogRepository;
import com.cosmicdeflation.cryptogenerator.repository.StrategyIterationRepository;
import com.cosmicdeflation.cryptogenerator.service.IterationService;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.*;

import static com.cosmicdeflation.cryptogenerator.entity.StrategyIteration.IterationStatus.IN_ERROR;

@Service
@Log4j2
public class IterationServiceImpl implements IterationService {

    @Autowired
    private ExceptionUtils exceptionUtils;


    @PersistenceContext
    private EntityManager entityManager;  // Usa l'EntityManager per gestire la sessione

    protected StrategyIterationRepository strategyIterationRepository;
    protected StrategyIterationLogRepository strategyIterationLogRepository;

    public IterationServiceImpl(
            StrategyIterationRepository strategyIterationRepository,
            StrategyIterationLogRepository strategyIterationLogRepository
    ) {
        this.strategyIterationRepository = strategyIterationRepository;
        this.strategyIterationLogRepository = strategyIterationLogRepository;
    }

    @Override
    public Date getDateOfNextIteration(TradingStrategy tradingStrategy) {
        Optional<StrategyIteration> optionalStrategyIteration = strategyIterationRepository.findTopByTradingStrategyOrderByIterationIndexDesc(tradingStrategy);
        Date iterationDate;
        if (optionalStrategyIteration.isPresent()) {
            StrategyIteration strategyIteration = optionalStrategyIteration.get();
            long multiplierByInterval = tradingStrategy.getIntervalType().milliseconds();
            iterationDate = DateUtils.convertToUtcDate(strategyIteration.getTimeOfIteration().getTime() + multiplierByInterval);
        } else {
            // normalizzo il dato, perchè almeno funziona anche per le strategie in realTime in simulazione!
            iterationDate = tradingStrategy.getStartDate();
        }
        return iterationDate;
    }

    @Override
    public Date getLastIterationDate(TradingStrategy tradingStrategy) {
        Optional<StrategyIteration> optionalStrategyIteration = strategyIterationRepository.findTopByTradingStrategyOrderByIterationIndexDesc(tradingStrategy);
        if (optionalStrategyIteration.isPresent()) {
            StrategyIteration strategyIteration = optionalStrategyIteration.get();
            return strategyIteration.getTimeOfIteration();
        } else {
            return tradingStrategy.getStartDate();
        }
    }

    @Override
    public Integer deleteAllByStrategy(TradingStrategy tradingStrategy) {
        strategyIterationLogRepository.deleteByStrategyIteration_TradingStrategy_Id(tradingStrategy.getId());
        return strategyIterationRepository.deleteAllByTradingStrategy(tradingStrategy);
    }

    @Override
    public Optional<StrategyIteration> getLastIterationDone(TradingStrategy tradingStrategy) {
        return strategyIterationRepository.findTopByTradingStrategyAndStatusEqualsOrderByIterationIndexDesc(tradingStrategy, IterationStatus.DONE);
    }

    public Integer getNextIterationIndex(TradingStrategy tradingStrategy) {
        Optional<StrategyIteration> optionalStrategyIteration = strategyIterationRepository.findTopByTradingStrategyOrderByIterationIndexDesc(tradingStrategy);
        if (optionalStrategyIteration.isPresent()) {
            StrategyIteration strategyIteration = optionalStrategyIteration.get();
            return strategyIteration.getIterationIndex() + 1;
        } else {
            return 0;
        }
    }

    @Override
    public void deleteAllExceptLastByStrategy(TradingStrategy strategy, StrategyIteration lastIteration) {
        List<StrategyIteration> allIterations = strategyIterationRepository.findAllByTradingStrategy(strategy);

        // Filtra tutte le iterazioni tranne l'ultima
        List<StrategyIteration> toDelete = allIterations.stream()
                .filter(iteration -> !iteration.getId().equals(lastIteration.getId()))
                .toList();

        strategyIterationLogRepository.deleteByStrategyIterationIn(toDelete);
        strategyIterationRepository.deleteAll(toDelete);
    }


    @Override
    public boolean isFirstIteration(TradingStrategy tradingStrategy) {
        long numberOfIteration = strategyIterationRepository.countByTradingStrategy(tradingStrategy);
        if (numberOfIteration == 0) {
            throw new RuntimeException("Error: the iteration count is zero, there may be an issue. It's possible that this method is being called prematurely. Please verify this.");
        }
        return numberOfIteration == 1L;
    }

    @Override
    public Optional<StrategyIteration> getLastIteration(TradingStrategy tradingStrategy) {
        return strategyIterationRepository.findTopByTradingStrategyOrderByIterationIndexDesc(tradingStrategy);
    }

    @Override
    public StrategyIteration createNewIterationByDate(TradingStrategy tradingStrategy, Date timeOfIteration, IterationStatus iterationStatus) throws IterationException {

        Integer nextIterationIndex = getNextIterationIndex(tradingStrategy);
        StrategyIteration interationInProgress = StrategyIteration.builder()
                .tradingStrategy(tradingStrategy)
                .timeOfIteration(timeOfIteration)
                .iterationIndex(nextIterationIndex)
                .executionTime(0)
                .status(iterationStatus).build();
        log.debug("Create and Save base iteration with index =" + nextIterationIndex + " for stategy= " + tradingStrategy.getId() + " name : " + tradingStrategy.getName());
        return saveIteration(interationInProgress);
    }

    @Override
    public StrategyIteration save(StrategyIteration strategyIteration) throws IterationException {
        List<StrategyIterationLog> strategyIterationLogList = new ArrayList<>();
        if (strategyIteration.getStrategyIterationLogList() != null) {
            strategyIterationLogList = new ArrayList<>(strategyIteration.getStrategyIterationLogList());
        }
        StrategyIteration savedIteration = saveIteration(strategyIteration);
        if (Objects.nonNull(strategyIterationLogList)) {
            strategyIterationLogList.forEach(strategyIterationLog -> {
                strategyIterationLog.setStrategyIteration(savedIteration);
                strategyIterationLogRepository.save(strategyIterationLog);
            });
        }
        return savedIteration;
    }

    private StrategyIteration saveIteration(StrategyIteration strategyIteration) throws IterationException {
        try {
            return strategyIterationRepository.save(strategyIteration);
        } catch (DataAccessException e) {

            // Pulizia della sessione corrente
            entityManager.clear();  // Svuota la sessione per evitare ulteriori errori

            // Rollback della transazione attuale
            // questa cosa va fatta perche altrimenti a fare il catch di questa eccezione riceviamo il seguente messaggio :
            //  org.hibernate.AssertionFailure: null id in com.cosmicdeflation.cryptogenerator.entity.StrategyIteration entry (don't flush the Session after an exception occurs)

            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();


            throw new IterationException(strategyIteration.getTimeOfIteration(), "Can't save Iteration: " + strategyIteration + " for strategyID: " + strategyIteration.getTradingStrategy().getId() + " message:" + e.getMessage(), e);
        }
    }

    @Override
    public Page<StrategyIteration> getIterationsByStrategy(TradingStrategy tradingStrategy, Pageable pageable) {
        return strategyIterationRepository.findAllByTradingStrategy(tradingStrategy, pageable);
    }


    @Override
    public Page<StrategyIteration> getIterationsInErrorByStrategy(TradingStrategy tradingStrategy, Pageable pageable) {
        log.debug("Retrieving iterations with IN_ERROR status for strategy ID: {}", tradingStrategy.getId());
        return strategyIterationRepository.findAllByTradingStrategyAndStatusOrderByIterationIndexDesc(tradingStrategy, IterationStatus.IN_ERROR, pageable);
    }

    @Override
    public void logExceptionErrorOnIteration(TradingStrategy tradingStrategy, Exception e) {
        StrategyIterationLog strategyIterationLog = StrategyIterationLog.builder()
                .operationDone(StrategyIterationLog.OperationDone.IN_ERROR)
                .logMessage(exceptionUtils.getExceptionMessagesWithCauses(e))
                .build();

        StrategyIteration iteration;

        Optional<StrategyIteration> lastIteration = getLastIteration(tradingStrategy);
        if (lastIteration.isPresent()) {
            iteration = lastIteration.get();
        } else {
            try {
                iteration = createNewIterationByDate(tradingStrategy, tradingStrategy.getStartDate(), IN_ERROR);
            } catch (IterationException ex) {
                log.error("Unable to create new iteration for strategy {}: {}", tradingStrategy.getId(), ex.getMessage(), ex);
                return;
            }
        }

        addLogToIteration(iteration, strategyIterationLog);

        try {
            iteration.setStatus(IN_ERROR);
            save(iteration);
        } catch (IterationException iterationException) {
            log.error("Error during iteration save! iteration: {} and Strategy: {}", iteration, tradingStrategy, iterationException);
        }
    }


    private void addLogToIteration(StrategyIteration iteration, StrategyIterationLog logEntry) {
        if (iteration.getStrategyIterationLogList() == null) {
            iteration.setStrategyIterationLogList(new ArrayList<>());
        }
        iteration.getStrategyIterationLogList().add(logEntry);
    }


}
