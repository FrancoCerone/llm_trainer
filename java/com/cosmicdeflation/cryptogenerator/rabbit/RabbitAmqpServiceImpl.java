package com.cosmicdeflation.cryptogenerator.rabbit;

import com.cosmicdeflation.cryptogenerator.dto.ProfitAndLossMessageDto;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.utils.RealTimeUtil;
import lombok.extern.log4j.Log4j2;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.Arrays;
import java.util.Date;

@Service
@Log4j2
public class RabbitAmqpServiceImpl implements AmqpService {

    AmqpAdmin amqpAdmin;

    QueueProvider queueProvider;

    QueueClientProvider queueClientProvider;

    RealTimeUtil realTimeUtil;


    RabbitAmqpServiceImpl(
            AmqpAdmin amqpAdmin,
            QueueProvider queueProvider,
            QueueClientProvider queueClientProvider,
            RealTimeUtil realTimeUtil
    ) {
        this.amqpAdmin = amqpAdmin;
        this.queueProvider = queueProvider;
        this.queueClientProvider = queueClientProvider;
        this.realTimeUtil = realTimeUtil;
    }

    @Override
    public Message convertAndSend(IntervalType intervalType, Object message, Date lastIterationTime) {

        RabbitTemplate rabbitTemplate = queueClientProvider.getQueueClient(intervalType);

        long shiftAheadMilliseconds = realTimeUtil.getActualTime().getTime() - lastIterationTime.getTime();
        long longExpiration = intervalType.milliseconds() - shiftAheadMilliseconds;
        Assert.isTrue(longExpiration >= 0, "The value of the TTL argument must be a non-negative integer");
        return sendessage(rabbitTemplate, message, longExpiration);
    }

    @Override
    public Message convertAndSend(IntervalType intervalType, Object message) {
        RabbitTemplate rabbitTemplate = queueClientProvider.getQueueClient(intervalType);
        return sendessage(rabbitTemplate, message, intervalType.milliseconds());
    }

    private Message sendessage(RabbitTemplate rabbitTemplate, Object object, long longExpiration) {
        String stringExpiration = String.valueOf(longExpiration);
        MessageProperties messageProperties = new MessageProperties();
        messageProperties.setExpiration(stringExpiration);
        messageProperties.setPriority(0);
        messageProperties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
        messageProperties.setContentEncoding("UTF-8");
        messageProperties.setContentType("application/json");

        MessageConverter messageConverter = rabbitTemplate.getMessageConverter();
        Message message = messageConverter.toMessage(object, messageProperties);
        rabbitTemplate.send(message);

        return message;
    }


    @Override
    public void purgeQueue(IntervalType intervalType) {
        Queue queue = queueProvider.getQueue(intervalType);
        RabbitAdmin rabbitAdmin = (RabbitAdmin) amqpAdmin;
        rabbitAdmin.purgeQueue(queue.getName(), false);
    }

    @Override
    public void purgeAllQueues() {
        RabbitAdmin rabbitAdmin = (RabbitAdmin) amqpAdmin;
        rabbitAdmin.purgeQueue("iteration", false);
        Arrays.stream(IntervalType.values()).forEach(intervalType -> {
            Queue queue = queueProvider.getQueue(intervalType);

            rabbitAdmin.purgeQueue(queue.getName(), false);
        });
    }

    @Override
    public int messageCount(String queueName) {
        return amqpAdmin.getQueueInfo(queueName).getMessageCount();
    }


    @Override
    public int messageCount(IntervalType intervalType) {
        Queue queue = queueProvider.getQueue(intervalType);
        return messageCount(queue.getName());
    }


    @Override
    public void convertAndSendToListenerQueue(Object message) {
        queueClientProvider.getIterationQueueClient()
                .convertAndSend(message);
    }

    @Override
    public void convertAndSendToImportQueue(Object message) {
        queueClientProvider.getCandleStickImporterQueueClient()
                .convertAndSend(message);
    }

    @Override
    public void convertAndSendToProfitAndLossQueue(ProfitAndLossMessageDto profitAndLossMessageDto) {
        queueClientProvider.getProfitAndLossQueueClient()
                .convertAndSend(profitAndLossMessageDto);
    }

    @Override
    public Message receiveMessage(IntervalType intervalType) {
        Queue queue = queueProvider.getQueue(intervalType);
        return queueClientProvider.getQueueClient(intervalType)
                .receive(queue.getName(), 1000L);
    }
}
