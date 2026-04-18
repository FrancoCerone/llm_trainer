package com.cosmicdeflation.cryptogenerator.rabbit;

import com.cosmicdeflation.cryptogenerator.dto.ProfitAndLossMessageDto;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import org.springframework.amqp.core.Message;

import java.util.Date;

public interface AmqpService {
    Message convertAndSend(IntervalType intervalType, Object object, Date lastIterationTime);

    Message convertAndSend(IntervalType intervalType, Object object);

    int messageCount(String queueName);

    int messageCount(IntervalType intervalType);

    void convertAndSendToListenerQueue(Object message);

    void convertAndSendToImportQueue(Object message);

    void convertAndSendToProfitAndLossQueue(ProfitAndLossMessageDto profitAndLossMessageDto);

    Message receiveMessage(IntervalType intervalType);

    void purgeQueue(IntervalType intervalType);

    void purgeAllQueues();
}
