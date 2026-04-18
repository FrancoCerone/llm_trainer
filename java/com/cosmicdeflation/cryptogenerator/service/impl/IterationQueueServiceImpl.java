package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.dto.IterationDto;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.rabbit.AmqpService;
import com.cosmicdeflation.cryptogenerator.service.IterationQueueService;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import com.cosmicdeflation.cryptogenerator.utils.RealTimeUtil;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

@Service
@Log4j2
public class IterationQueueServiceImpl implements IterationQueueService {

    public IterationQueueServiceImpl(AmqpService amqpService, RealTimeUtil realTimeUtil) {
        this.amqpService = amqpService;
        this.realTimeUtil = realTimeUtil;
    }


    private final AmqpService amqpService;
    private final RealTimeUtil realTimeUtil;

    public void send(TradingStrategy tradingStrategy, Optional<StrategyIteration> strategyIterationOpt, IntervalType intervalType) {
        if (tradingStrategy.getStatus().equals(TradingStrategy.Status.ACTIVE)) {
            if (strategyIterationOpt.isPresent()) {
                StrategyIteration strategyIteration = strategyIterationOpt.get();

                Date actualIterationTime = strategyIteration.getTimeOfIteration();
                Date nextIterationTime = DateUtils.convertToUtcDate(actualIterationTime.getTime() + intervalType.milliseconds());

                IterationDto iterationDto = IterationDto.builder().strategyId(tradingStrategy.getId()).build();

                if (nextIterationTime.before(realTimeUtil.getActualTime())) {
                    log.debug("Sending iterationDto on amqpService.convertAndSend strategyID: {} strategy index:{}", strategyIteration.getId(), strategyIteration.getIterationIndex());
                    amqpService.convertAndSendToListenerQueue(iterationDto);
                } else {
                    log.debug("Sending iterationDto on amqpService.convertAndSend strategyID: {} strategy index:{}", strategyIteration.getId(), strategyIteration.getIterationIndex());
                    amqpService.convertAndSend(intervalType, iterationDto, actualIterationTime);
                }
            } else {
                log.warn("Strategy with id: {} has no iterations in DB, please check!", tradingStrategy.getId());
            }
        }
    }

    @Override
    public void rescheduleDueToFutureExecutionTime(IterationDto iteration) {
        // TODO: ottimizza in maniera che vada nella coda superiore
        amqpService.convertAndSend(IntervalType.ONE_MINUTE, iteration);
    }


}
