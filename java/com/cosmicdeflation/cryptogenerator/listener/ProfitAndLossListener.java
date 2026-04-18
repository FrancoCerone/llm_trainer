package com.cosmicdeflation.cryptogenerator.listener;

import com.cosmicdeflation.cryptogenerator.dto.ProfitAndLossMessageDto;
import com.cosmicdeflation.cryptogenerator.dto.StrategyStatus;
import com.cosmicdeflation.cryptogenerator.entity.IterationProfitAndLoss;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.ProfitAndLossException;
import com.cosmicdeflation.cryptogenerator.repository.IterationProfitAndLossRepository;
import com.cosmicdeflation.cryptogenerator.service.IterationService;
import com.cosmicdeflation.cryptogenerator.service.ProfitAndLossPageableService;
import com.cosmicdeflation.cryptogenerator.service.ResourceAccessService;
import com.cosmicdeflation.cryptogenerator.utils.AuthenticationUtils;
import com.cosmicdeflation.cryptogenerator.utils.IntervalUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;


@Component
@Log4j2
@RequiredArgsConstructor
public class ProfitAndLossListener {

    private final IterationService iterationService;
    private final ProfitAndLossPageableService profitAndLossService;
    private final IterationProfitAndLossRepository iterationProfitAndLossRepository;

    @Autowired
    private ResourceAccessService unauthenticatedResourceAccessService;

    // Mappa per memorizzare i messaggi già elaborati
    private final Map<Integer, Boolean> processingStrategies = new ConcurrentHashMap<>();


    @RabbitListener(
            queues = "${rabbitmq.queue.profit-and-loss.name}",
            containerFactory = "profitAndLossListenerContainerFactory"
    )
    @Transactional
    public void receiveMessageFromProfitAndLossQueue(ProfitAndLossMessageDto messageDto) {
        if (messageDto == null || messageDto.getStrategyId() == null) {
            log.warn("Received null or invalid ProfitAndLossMessageDto");
            return;
        }

        Integer strategyId = messageDto.getStrategyId();
        if (processingStrategies.putIfAbsent(strategyId, true) != null) {
            log.debug("Profit And Loss Strategy {} already being processed", strategyId);
            return;
        }

        long startTime = System.currentTimeMillis();
        Date fromDate = null;
        Date toDate = null;

        try {
            TradingStrategy tradingStrategy = unauthenticatedResourceAccessService.getTradingStrategy(strategyId);
            AuthenticationUtils.configureAuthentication(tradingStrategy.getUser().getUsername());
            if (tradingStrategy.getStatus().equals(TradingStrategy.Status.INTERRUPTED)) {
                return;  // Strategy INTERRUPTED not need P&L
            }
            Optional<IterationProfitAndLoss> lastIterationProfit = getLastIterationProfit(tradingStrategy);
            if (lastIterationProfit.isPresent() && isCompletedCalculated(lastIterationProfit.get(), tradingStrategy)) {
                return;  // P&L already Calculated
            }

            fromDate = calculateFromDate(lastIterationProfit, tradingStrategy);
            toDate = calculateToDate(tradingStrategy);
            int pageSize = calculatePageSize(fromDate, toDate, tradingStrategy.getIntervalType());

            profitAndLossService.getProfitAndLoss(
                    strategyId,
                    fromDate,
                    toDate,
                    tradingStrategy.getProfitAndLossCurrency(),
                    Pageable.ofSize(pageSize)
            );

            clearCacheForStrategy(tradingStrategy.getId());

        } catch (ProfitAndLossException ex) {
            log.warn("P&L business exception for strategy {}: {}", strategyId, ex.getMessage(), ex);
        } catch (Exception ex) {
            log.error("Unexpected error during P&L calc for strategy {}: {}", strategyId, ex.getMessage(), ex);
        } finally {
            processingStrategies.remove(strategyId);
            long elapsedTime = System.currentTimeMillis() - startTime;
            log.info(
                    "ProfitAndLoss processing for strategy {} completed in {} ms (from: {}, to: {})",
                    strategyId,
                    elapsedTime,
                    Optional.ofNullable(fromDate).map(Date::toString).orElse("N/A"),
                    Optional.ofNullable(toDate).map(Date::toString).orElse("N/A")
            );
        }

    }


    private boolean isCompletedCalculated(IterationProfitAndLoss iterationProfitAndLoss, TradingStrategy tradingStrategy) {
        Date iterationDate = iterationProfitAndLoss.getIterationDate();
        Date date = IntervalUtils.addTime(iterationDate, tradingStrategy.getIntervalType());
        if (date.compareTo(tradingStrategy.getEndDate()) >= 0) {
            return true;
        }
        return false;
    }

    private int calculatePageSize(Date fromDate, Date toDate, IntervalType intervalType) {
        return (int) IntervalUtils.calculateNumberOfElementByIntervalType(fromDate, toDate, intervalType);
    }

    private Date calculateToDate(TradingStrategy tradingStrategy) {
        if (StrategyStatus.COMPLETED.name().equals(tradingStrategy.getStatus().name())) {
            return tradingStrategy.getEndDate();
        }

        Optional<StrategyIteration> lastIterationOpt = iterationService.getLastIteration(tradingStrategy);
        if (lastIterationOpt.isEmpty()) {
            throw new IllegalStateException("Strategy is RUNNING but no StrategyIteration found.");
        }

        return lastIterationOpt.get().getTimeOfIteration();
    }

    private Date calculateFromDate(Optional<IterationProfitAndLoss> lastIterationProfit, TradingStrategy tradingStrategy) {
        return lastIterationProfit
                .map(IterationProfitAndLoss::getIterationDate)
                .orElse(tradingStrategy.getStartDate());
    }

    private Optional<IterationProfitAndLoss> getLastIterationProfit(TradingStrategy tradingStrategy) {
        return iterationProfitAndLossRepository.findTopByTradingStrategyOrderByIterationDateDesc(tradingStrategy);
    }


    public void clearCacheForStrategy(Integer strategyId) {
        processingStrategies.remove(strategyId);
    }


}
