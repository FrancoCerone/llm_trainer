package com.cosmicdeflation.cryptogenerator.rabbit;

import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import org.springframework.amqp.core.Queue;

public interface QueueProvider {
    Queue getQueue(IntervalType intervalType);
}
