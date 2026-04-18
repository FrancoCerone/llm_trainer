package com.cosmicdeflation.cryptogenerator.rabbit;

import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

public interface QueueClientProvider {
    RabbitTemplate getQueueClient(IntervalType intervalType);

    RabbitTemplate getIterationQueueClient();

    RabbitTemplate getProfitAndLossQueueClient();

    RabbitTemplate getCandleStickImporterQueueClient();
}
