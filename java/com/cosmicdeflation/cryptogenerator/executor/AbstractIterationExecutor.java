package com.cosmicdeflation.cryptogenerator.executor;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration.IterationStatus;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.AssetServiceException;
import com.cosmicdeflation.cryptogenerator.exception.IterationException;
import com.cosmicdeflation.cryptogenerator.exception.OrderException;
import com.cosmicdeflation.cryptogenerator.service.*;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractor;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractorException;
import com.cosmicdeflation.cryptogenerator.strategy.util.StrategyUtil;
import com.cosmicdeflation.cryptogenerator.utils.AuthenticationUtils;
import com.cosmicdeflation.cryptogenerator.utils.IntervalUtils;
import com.cosmicdeflation.cryptogenerator.utils.RealTimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Objects;
import java.util.Optional;

import static com.cosmicdeflation.cryptogenerator.entity.TradingStrategy.Status.*;

@Slf4j
public abstract class AbstractIterationExecutor implements IterationExecutor {

    @Autowired
    RealTimeUtil realTimeUtil;

    @Autowired
    protected ParameterExtractor parameterExtractor;

    @Autowired
    protected CandleStickService candleStickService;

    @Autowired
    protected OrderService orderService;

    @Autowired
    protected IterationService iterationService;


    @Autowired
    private ResourceAccessService unauthenticatedResourceAccessService;

    @Autowired
    protected ResourceAccessService resourceAccessService;

    @Autowired
    protected TradingStrategyService strategyService;

    @Autowired
    protected TradeService tradeService;


    private void configureAuthenticatedUser(Integer strategyId) {
        TradingStrategy tradingStrategy = unauthenticatedResourceAccessService.getTradingStrategy(strategyId);
        AuthenticationUtils.configureAuthentication(tradingStrategy.getUser().getUsername());
    }


    public StrategyIteration execute(TradingStrategy tradingStrategy, Date timeOfIteration) throws IterationException {
        configureAuthenticatedUser(tradingStrategy.getId());
        StrategyIteration strategyIteration = iterationService.createNewIterationByDate(tradingStrategy, timeOfIteration, IterationStatus.IN_PROGRESS);
        log.debug(String.format("Start iteration -> Time: %s, Strategy ID: %s, #%s", timeOfIteration, tradingStrategy.getId(), strategyIteration.getIterationIndex()));

        long start = System.currentTimeMillis();
        NormalizationRule normalizationRule;
        try {
            normalizationRule = candleStickService.getNormalizationRule(Exchange.valueOf(tradingStrategy.getExchange()), Market.valueOf(tradingStrategy.getMarket()), tradingStrategy.getIntervalType());
        } catch (AssetServiceException e) {
            throw new IterationException(timeOfIteration, e.getMessage());
        }
        Date normalizedNow = IntervalUtils.normalizeDateByIntervalType(normalizationRule, realTimeUtil.getActualTime(), tradingStrategy.getIntervalType());
        if (!isStrategyTerminated(tradingStrategy, strategyIteration)
                && !tradingStrategy.isSimulation() && timeOfIteration.before(normalizedNow)) {
            log.info(String.format(
                    "Skipping future iteration -> Time: %s, Strategy ID: %s, #%s",
                    timeOfIteration, tradingStrategy.getId(), strategyIteration.getIterationIndex()
            ));
            strategyIteration.setStatus(IterationStatus.SKIPPED);

            //caso eccexionale in cui la strategia è ancora in TO_RUN, allora la mettiamo ACTIVE
            if (tradingStrategy.getStatus().equals(TO_RUN)) {
                setStrategyStatus(tradingStrategy, ACTIVE);
            }
        } else if (isStrategyInterrupted(tradingStrategy)) {
            setStrategyIterationStatus(strategyIteration, IterationStatus.INTERRUPTED);
        } else if (isStrategyTerminated(tradingStrategy, strategyIteration)) {
            try {
                onStrategyTerminated(tradingStrategy, strategyIteration);
                logEndOfStrategy(tradingStrategy);
                setStrategyStatus(tradingStrategy, COMPLETED);
                setStrategyIterationStatus(strategyIteration, IterationStatus.DONE);
            } catch (OrderException orderException) {
                throw new IterationException(timeOfIteration, orderException.getMessage(), orderException);
            }
        } else {
            try {
                if (iterationService.isFirstIteration(tradingStrategy)) {
                    setStrategyStatus(tradingStrategy, ACTIVE);
                    strategyIteration = initializeStrategyOnFirstIteration(strategyIteration);
                }
                strategyIteration = doIteration(strategyIteration);
                if (!Objects.equals(strategyIteration.getStatus(), IterationStatus.CANDLESTICK_MISSING)) {
                    strategyIteration.setStatus(IterationStatus.DONE);
                }
            } catch (Exception e) {
                log.error(String.format(
                        "End iteration in ERROR  -> Time: %s, Strategy ID: %s, #%s, TookTime: %sms",
                        timeOfIteration,
                        tradingStrategy.getId(),
                        strategyIteration.getIterationIndex(),
                        strategyIteration.getExecutionTime()
                ));
                log.error("Exception during iteration: " + e.getMessage(), e);
                setStrategyIterationStatus(strategyIteration, IterationStatus.IN_ERROR);
                setStrategyStatus(tradingStrategy, IN_ERROR);
                throw new IterationException(timeOfIteration, e.getMessage(), e);
            }
        }

        strategyIteration.setExecutionTime((int) (System.currentTimeMillis() - start));
        strategyService.update(tradingStrategy.getId(), tradingStrategy);
        strategyIteration = iterationService.save(strategyIteration);

        logIterationDone(tradingStrategy, timeOfIteration, strategyIteration);
        manageIterationData(tradingStrategy, strategyIteration);
        return strategyIteration;
    }


    private void logIterationDone(TradingStrategy tradingStrategy, Date timeOfIteration, StrategyIteration strategyIteration) {
        if (!strategyIteration.getStatus().equals(IterationStatus.DONE)) {
            logInfo(tradingStrategy, timeOfIteration, strategyIteration);
        } else {
            int calculateFrequencyByTimeExecution = StrategyUtil.calculateFrequencyByTimeExecution(strategyIteration.getExecutionTime());
            if (strategyIteration.getIterationIndex() % calculateFrequencyByTimeExecution == 0) {
                logInfo(tradingStrategy, timeOfIteration, strategyIteration);
            }
        }
    }

    private void logInfo(TradingStrategy tradingStrategy, Date timeOfIteration, StrategyIteration strategyIteration) {
        log.info(String.format(
                "End iteration  -> Time: %s, Strategy ID: %s, #%s, TookTime: %sms, Status: %s",
                timeOfIteration,
                tradingStrategy.getId(),
                strategyIteration.getIterationIndex(),
                strategyIteration.getExecutionTime(),
                strategyIteration.getStatus()
        ));
    }

    private void manageIterationData(TradingStrategy tradingStrategy, StrategyIteration lastIteration) {
        if (TradingStrategy.Status.COMPLETED.equals(tradingStrategy.getStatus()) &&
                !tradingStrategy.isPreserveIterationData()) {
            iterationService.deleteAllByStrategy(tradingStrategy);
        } else if (!tradingStrategy.isPreserveIterationData()) {
            iterationService.deleteAllExceptLastByStrategy(tradingStrategy, lastIteration);
        }
    }


    private void setStrategyIterationStatus(StrategyIteration strategyIteration, IterationStatus interrupted) {
        strategyIteration.setStatus(interrupted);
    }

    private boolean isStrategyInterrupted(TradingStrategy tradingStrategy) {
        return tradingStrategy.getStatus().name().equals(StrategyStatus.INTERRUPTED.name());

    }

    protected void logEndOfStrategy(TradingStrategy tradingStrategy) {
        log.info("Strategy with ID: " + tradingStrategy.getId() + " is ended ");
    }

    protected boolean isStrategyTerminated(TradingStrategy tradingStrategy, StrategyIteration strategyIteration) throws IterationException {
        return (tradingStrategy.getEndDate() != null && tradingStrategy.getEndDate().compareTo(strategyIteration.getTimeOfIteration()) <= 0);
    }

    /**
     * Hook chiamato UNA SOLA VOLTA quando la strategia è terminata.
     * Le sottoclassi possono sovrascriverlo per aggiungere logiche (es: chiusura ordini).
     */
    protected abstract void onStrategyTerminated(TradingStrategy strategy, StrategyIteration iteration) throws IterationException, OrderException;


    protected abstract StrategyIteration doIteration(StrategyIteration actualIteration) throws IterationException, ParameterExtractorException, OrderException;

    private void setStrategyStatus(TradingStrategy tradingStrategy, TradingStrategy.Status status) {
        tradingStrategy.setStatus(status);
    }

    protected Optional<CandleStickDto> getCandleStick(Date date, TradingStrategy tradingStrategy) throws AssetServiceException {
        String baseAsset = tradingStrategy.getBaseAsset();
        String quoteAsset = tradingStrategy.getQuoteAsset();
        Exchange exchange = Exchange.valueOf(tradingStrategy.getExchange());
        Market market = Market.valueOf(tradingStrategy.getMarket());
        IntervalType intervalType = tradingStrategy.getIntervalType();
        return candleStickService.getCandleStick(date, baseAsset, quoteAsset, exchange, market, intervalType);
    }
}
