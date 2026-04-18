package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.dto.ProfitAndLossMessageDto;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.rabbit.AmqpService;
import com.cosmicdeflation.cryptogenerator.service.ProfitAndLossQueueService;
import com.cosmicdeflation.cryptogenerator.strategy.util.StrategyUtil;
import com.cosmicdeflation.cryptogenerator.utils.RealTimeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

@Service
public class ProfitAndLossQueueServiceImpl implements ProfitAndLossQueueService {


    @Autowired
    private RealTimeUtil realTimeUtil;

    @Autowired
    private AmqpService amqpService;

    public void send(TradingStrategy tradingStrategy, Optional<StrategyIteration> strategyIterationOpt) {

        boolean isCompleted = tradingStrategy.getStatus() == TradingStrategy.Status.COMPLETED;
        boolean isActive = tradingStrategy.getStatus() == TradingStrategy.Status.ACTIVE;

        if (!isCompleted && !isActive) return;

        Date timeOfIteration = strategyIterationOpt
                .map(StrategyIteration::getTimeOfIteration)
                .orElse(tradingStrategy.getEndDate());

        // alla prima iterazione non mandiamo
        if (timeOfIteration == null || timeOfIteration.compareTo(tradingStrategy.getStartDate()) <= 0) return;

        boolean isBacktest = realTimeUtil.isBacktestDate(timeOfIteration);

        if (isCompleted) {
            // inviamo sempre se la strategia è completata
            sendMessage(tradingStrategy);
        } else if (isBacktest) {
            // inviamo meno frequentemente in backtest
            if (strategyIterationOpt.isPresent()) {
                StrategyIteration iteration = strategyIterationOpt.get();
                Integer executionTime = iteration.getExecutionTime();
                if (iteration.getIterationIndex() % StrategyUtil.calculateFrequencyByTimeExecution(executionTime) == 0) {
                    sendMessage(tradingStrategy);
                }
            }
        } else {
            // real-time: inviamo sempre
            sendMessage(tradingStrategy);
        }
    }

    private void sendMessage(TradingStrategy tradingStrategy) {
        amqpService.convertAndSendToProfitAndLossQueue(ProfitAndLossMessageDto.builder()
                .strategyId(tradingStrategy.getId())
                .build());
    }


}
