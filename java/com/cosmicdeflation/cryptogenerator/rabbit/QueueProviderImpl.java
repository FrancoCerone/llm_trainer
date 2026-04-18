package com.cosmicdeflation.cryptogenerator.rabbit;

import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.QueueNotFound;
import org.springframework.amqp.core.Queue;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.Map;

@Service
public class QueueProviderImpl implements QueueProvider {
    private final Map<IntervalType, Queue> queueMap = new EnumMap<>(IntervalType.class);

    public QueueProviderImpl(
            Queue oneMinuteIterationQueue,
            Queue threeMinutesIterationQueue,
            Queue fiveMinutesIterationQueue,
            Queue fifteenMinutesIterationQueue,
            Queue halfHourlyIterationQueue,
            Queue oneHourIterationQueue,
            Queue twoHourlyIterationQueue,
            Queue fourHourlyIterationQueue,
            Queue sixHourlyIterationQueue,
            Queue eightHourlyIterationQueue,
            Queue twelveHourlyIterationQueue,
            Queue dailyIterationQueue,
            Queue threeDailyIterationQueue,
            Queue weeklyIterationQueue,
            Queue monthlyIterationQueue
    ) {

        queueMap.put(IntervalType.ONE_MINUTE, oneMinuteIterationQueue);
        queueMap.put(IntervalType.THREE_MINUTES, threeMinutesIterationQueue);
        queueMap.put(IntervalType.FIVE_MINUTES, fiveMinutesIterationQueue);
        queueMap.put(IntervalType.FIFTEEN_MINUTES, fifteenMinutesIterationQueue);
        queueMap.put(IntervalType.HALF_HOURLY, halfHourlyIterationQueue);
        queueMap.put(IntervalType.HOURLY, oneHourIterationQueue);
        queueMap.put(IntervalType.TWO_HOURLY, twoHourlyIterationQueue);
        queueMap.put(IntervalType.FOUR_HOURLY, fourHourlyIterationQueue);
        queueMap.put(IntervalType.SIX_HOURLY, sixHourlyIterationQueue);
        queueMap.put(IntervalType.EIGHT_HOURLY, eightHourlyIterationQueue);
        queueMap.put(IntervalType.TWELVE_HOURLY, twelveHourlyIterationQueue);
        queueMap.put(IntervalType.DAILY, dailyIterationQueue);
        queueMap.put(IntervalType.THREE_DAILY, threeDailyIterationQueue);
        queueMap.put(IntervalType.WEEKLY, weeklyIterationQueue);
        queueMap.put(IntervalType.MONTHLY, monthlyIterationQueue);
    }

    @Override
    public Queue getQueue(IntervalType intervalType) {
        return queueMap.computeIfAbsent(intervalType, t -> {
            throw new QueueNotFound(intervalType);
        });
    }
}