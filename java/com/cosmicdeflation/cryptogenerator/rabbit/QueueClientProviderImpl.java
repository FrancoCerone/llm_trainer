package com.cosmicdeflation.cryptogenerator.rabbit;

import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.AmqpTemplateNotFound;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.Map;

@Service
public class QueueClientProviderImpl implements QueueClientProvider {
    private final Map<IntervalType, RabbitTemplate> rabbitTemplateMap = new EnumMap<>(IntervalType.class);
    private final RabbitTemplate profitAndLossQueueClient;
    private final RabbitTemplate iterationQueueClient;
    private final RabbitTemplate candleStickImporterQueueClient;

    public QueueClientProviderImpl(
            RabbitTemplate iterationQueueClient,
            RabbitTemplate profitAndLossQueueClient,
            RabbitTemplate candleStickImporterQueueClient,
            RabbitTemplate oneMinuteIterationQueueClient,
            RabbitTemplate threeMinutesIterationQueueClient,
            RabbitTemplate fiveMinutesIterationQueueClient,
            RabbitTemplate fifteenMinutesIterationQueueClient,
            RabbitTemplate halfHourlyIterationQueueClient,
            RabbitTemplate oneHourIterationQueueClient,
            RabbitTemplate twoHourlyIterationQueueClient,
            RabbitTemplate fourHourlyIterationQueueClient,
            RabbitTemplate sixHourlyIterationQueueClient,
            RabbitTemplate eightHourlyIterationQueueClient,
            RabbitTemplate twelveHourlyIterationQueueClient,
            RabbitTemplate dailyIterationQueueClient,
            RabbitTemplate threeDailyIterationQueueClient,
            RabbitTemplate weeklyIterationQueueClient,
            RabbitTemplate monthlyIterationQueueClient
    ) {

        this.iterationQueueClient = iterationQueueClient;
        this.profitAndLossQueueClient = profitAndLossQueueClient;
        this.candleStickImporterQueueClient = candleStickImporterQueueClient;
        this.rabbitTemplateMap.put(IntervalType.ONE_MINUTE, oneMinuteIterationQueueClient);
        this.rabbitTemplateMap.put(IntervalType.THREE_MINUTES, threeMinutesIterationQueueClient);
        this.rabbitTemplateMap.put(IntervalType.FIVE_MINUTES, fiveMinutesIterationQueueClient);
        this.rabbitTemplateMap.put(IntervalType.FIFTEEN_MINUTES, fifteenMinutesIterationQueueClient);
        this.rabbitTemplateMap.put(IntervalType.HALF_HOURLY, halfHourlyIterationQueueClient);
        this.rabbitTemplateMap.put(IntervalType.HOURLY, oneHourIterationQueueClient);
        this.rabbitTemplateMap.put(IntervalType.TWO_HOURLY, twoHourlyIterationQueueClient);
        this.rabbitTemplateMap.put(IntervalType.FOUR_HOURLY, fourHourlyIterationQueueClient);
        this.rabbitTemplateMap.put(IntervalType.SIX_HOURLY, sixHourlyIterationQueueClient);
        this.rabbitTemplateMap.put(IntervalType.EIGHT_HOURLY, eightHourlyIterationQueueClient);
        this.rabbitTemplateMap.put(IntervalType.TWELVE_HOURLY, twelveHourlyIterationQueueClient);
        this.rabbitTemplateMap.put(IntervalType.DAILY, dailyIterationQueueClient);
        this.rabbitTemplateMap.put(IntervalType.THREE_DAILY, threeDailyIterationQueueClient);
        this.rabbitTemplateMap.put(IntervalType.WEEKLY, weeklyIterationQueueClient);
        this.rabbitTemplateMap.put(IntervalType.MONTHLY, monthlyIterationQueueClient);
    }

    @Override
    public RabbitTemplate getQueueClient(IntervalType intervalType) {
        return rabbitTemplateMap.computeIfAbsent(intervalType, t -> {
            throw new AmqpTemplateNotFound(intervalType);
        });
    }

    @Override
    public RabbitTemplate getProfitAndLossQueueClient() {
        return this.profitAndLossQueueClient;
    }

    @Override
    public RabbitTemplate getIterationQueueClient() {
        return this.iterationQueueClient;
    }

    @Override
    public RabbitTemplate getCandleStickImporterQueueClient() {
        return this.candleStickImporterQueueClient;
    }
}
