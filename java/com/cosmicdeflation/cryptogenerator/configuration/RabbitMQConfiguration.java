package com.cosmicdeflation.cryptogenerator.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.log4j.Log4j2;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.ConditionalRejectingErrorHandler;
import org.springframework.amqp.rabbit.support.ListenerExecutionFailedException;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.ErrorHandler;

import java.util.Map;

@EnableRabbit
@Configuration
public class RabbitMQConfiguration {

    @Value("${rabbitmq.queue.iteration.name}")
    private String iterationQueueName;

    @Value("${rabbitmq.queue.one-minute-delay-iteration.name}")
    private String oneMinuteIterationQueueName;

    @Value("${rabbitmq.queue.three-minutes-delay-iteration.name}")
    private String threeMinutesIterationQueueName;

    @Value("${rabbitmq.queue.five-minutes-delay-iteration.name}")
    private String fiveMinutesIterationQueueName;

    @Value("${rabbitmq.queue.fifteen-minutes-delay-iteration.name}")
    private String fifteenMinutesIterationQueueName;

    @Value("${rabbitmq.queue.half-hourly-delay-iteration.name}")
    private String halfHourlyIterationQueueName;

    @Value("${rabbitmq.queue.one-hour-delay-iteration.name}")
    private String oneHourIterationQueueName;

    @Value("${rabbitmq.queue.two-hourly-delay-iteration.name}")
    private String twoHourlyIterationQueueName;

    @Value("${rabbitmq.queue.four-hourly-delay-iteration.name}")
    private String fourHourlyIterationQueueName;

    @Value("${rabbitmq.queue.six-hourly-delay-iteration.name}")
    private String sixHourlyIterationQueueName;

    @Value("${rabbitmq.queue.eight-hourly-delay-iteration.name}")
    private String eightHourlyIterationQueueName;

    @Value("${rabbitmq.queue.twelve-hourly-delay-iteration.name}")
    private String twelveHourlyIterationQueueName;

    @Value("${rabbitmq.queue.daily-delay-iteration.name}")
    private String dailyIterationQueueName;

    @Value("${rabbitmq.queue.three-daily-delay-iteration.name}")
    private String threeDailyIterationQueueName;

    @Value("${rabbitmq.queue.weekly-delay-iteration.name}")
    private String weeklyIterationQueueName;

    @Value("${rabbitmq.queue.monthly-delay-iteration.name}")
    private String monthlyIterationQueueName;

    @Value("${rabbitmq.queue.profit-and-loss.name}")
    private String profitAndLossQueueName;

    @Value("${rabbitmq.queue.candleStick-importer.name}")
    private String candleStickImporterQueueName;

    @Value("${rabbitmq.queue.one-minute-delay-iteration.ttl}")
    private Long oneMinuteIterationQueueTtl;

    @Value("${rabbitmq.queue.three-minutes-delay-iteration.ttl}")
    private Long threeMinutesIterationQueueTtl;

    @Value("${rabbitmq.queue.five-minutes-delay-iteration.ttl}")
    private Long fiveMinutesIterationQueueTtl;

    @Value("${rabbitmq.queue.fifteen-minutes-delay-iteration.ttl}")
    private Long fifteenMinutesIterationQueueTtl;

    @Value("${rabbitmq.queue.half-hourly-delay-iteration.ttl}")
    private Long halfHourlyIterationQueueTtl;

    @Value("${rabbitmq.queue.one-hour-delay-iteration.ttl}")
    private Long oneHourIterationQueueTtl;

    @Value("${rabbitmq.queue.two-hourly-delay-iteration.ttl}")
    private Long twoHourlyIterationQueueTtl;

    @Value("${rabbitmq.queue.four-hourly-delay-iteration.ttl}")
    private Long fourHourlyIterationQueueTtl;

    @Value("${rabbitmq.queue.six-hourly-delay-iteration.ttl}")
    private Long sixHourlyIterationQueueTtl;

    @Value("${rabbitmq.queue.eight-hourly-delay-iteration.ttl}")
    private Long eightHourlyIterationQueueTtl;

    @Value("${rabbitmq.queue.twelve-hourly-delay-iteration.ttl}")
    private Long twelveHourlyIterationQueueTtl;

    @Value("${rabbitmq.queue.daily-delay-iteration.ttl}")
    private Long dailyIterationQueueTtl;

    @Value("${rabbitmq.queue.three-daily-delay-iteration.ttl}")
    private Long threeDailyIterationQueueTtl;

    @Value("${rabbitmq.queue.weekly-delay-iteration.ttl}")
    private Long weeklyIterationQueueTtl;

    @Value("${rabbitmq.queue.monthly-delay-iteration.ttl}")
    private Long monthlyIterationQueueTtl;

    @Value("${rabbitmq.exchange.iteration-exchange}")
    private String iterationExchange;
    @Value("${rabbitmq.exchange.delayed-iteration-exchange}")
    private String delayedIterationExchange;

    @Value("${spring.rabbitmq.username}")
    private String username;
    @Value("${spring.rabbitmq.password}")
    private String password;
    @Value("${spring.rabbitmq.host}")
    private String host;
    @Value("${spring.rabbitmq.port}")
    private int port;
    @Value("${spring.rabbitmq.virtualhost}")
    private String virtualHost;

    private Map<String, Object> getQueueParams(Object ttl, Object routingKey, String exchange) {
        return Map.of(
                "x-message-ttl", ttl,
                "x-dead-letter-routing-key", routingKey,
                "x-dead-letter-exchange", exchange
        );
    }

    @Bean
    public Queue iterationQueue() {
        return new Queue(iterationQueueName, true, false, false);
    }

    @Bean
    public Queue profitAndLossQueue() {
        return new Queue(profitAndLossQueueName, true, false, false);
    }

    @Bean
    public Queue candleStickImportQueue() {
        return new Queue(candleStickImporterQueueName, true, false, false);
    }


    @Bean
    public Queue oneMinuteIterationQueue() {
        Map<String, Object> queueArguments = getQueueParams(oneMinuteIterationQueueTtl, iterationQueueName, iterationExchange);
        return new Queue(oneMinuteIterationQueueName, true, false, false, queueArguments);
    }

    @Bean
    public Queue threeMinutesIterationQueue() {
        Map<String, Object> queueArguments = getQueueParams(threeMinutesIterationQueueTtl, iterationQueueName, iterationExchange);
        return new Queue(threeMinutesIterationQueueName, true, false, false, queueArguments);
    }

    @Bean
    public Queue fiveMinutesIterationQueue() {
        Map<String, Object> queueArguments = getQueueParams(fiveMinutesIterationQueueTtl, iterationQueueName, iterationExchange);
        return new Queue(fiveMinutesIterationQueueName, true, false, false, queueArguments);
    }

    @Bean
    public Queue fifteenMinutesIterationQueue() {
        Map<String, Object> queueArguments = getQueueParams(fifteenMinutesIterationQueueTtl, iterationQueueName, iterationExchange);
        return new Queue(fifteenMinutesIterationQueueName, true, false, false, queueArguments);
    }

    @Bean
    public Queue halfHourlyIterationQueue() {
        Map<String, Object> queueArguments = getQueueParams(halfHourlyIterationQueueTtl, iterationQueueName, iterationExchange);
        return new Queue(halfHourlyIterationQueueName, true, false, false, queueArguments);
    }

    @Bean
    public Queue oneHourIterationQueue() {
        Map<String, Object> queueArguments = getQueueParams(oneHourIterationQueueTtl, iterationQueueName, iterationExchange);
        return new Queue(oneHourIterationQueueName, true, false, false, queueArguments);
    }

    @Bean
    public Queue twoHourlyIterationQueue() {
        Map<String, Object> queueArguments = getQueueParams(twoHourlyIterationQueueTtl, iterationQueueName, iterationExchange);
        return new Queue(twoHourlyIterationQueueName, true, false, false, queueArguments);
    }

    @Bean
    public Queue fourHourlyIterationQueue() {
        Map<String, Object> queueArguments = getQueueParams(fourHourlyIterationQueueTtl, iterationQueueName, iterationExchange);
        return new Queue(fourHourlyIterationQueueName, true, false, false, queueArguments);
    }

    @Bean
    public Queue sixHourlyIterationQueue() {
        Map<String, Object> queueArguments = getQueueParams(sixHourlyIterationQueueTtl, iterationQueueName, iterationExchange);
        return new Queue(sixHourlyIterationQueueName, true, false, false, queueArguments);
    }

    @Bean
    public Queue eightHourlyIterationQueue() {
        Map<String, Object> queueArguments = getQueueParams(eightHourlyIterationQueueTtl, iterationQueueName, iterationExchange);
        return new Queue(eightHourlyIterationQueueName, true, false, false, queueArguments);
    }

    @Bean
    public Queue twelveHourlyIterationQueue() {
        Map<String, Object> queueArguments = getQueueParams(twelveHourlyIterationQueueTtl, iterationQueueName, iterationExchange);
        return new Queue(twelveHourlyIterationQueueName, true, false, false, queueArguments);
    }

    @Bean
    public Queue dailyIterationQueue() {
        Map<String, Object> queueArguments = getQueueParams(dailyIterationQueueTtl, iterationQueueName, iterationExchange);
        return new Queue(dailyIterationQueueName, true, false, false, queueArguments);
    }

    @Bean
    public Queue threeDailyIterationQueue() {
        Map<String, Object> queueArguments = getQueueParams(threeDailyIterationQueueTtl, iterationQueueName, iterationExchange);
        return new Queue(threeDailyIterationQueueName, true, false, false, queueArguments);
    }

    @Bean
    public Queue weeklyIterationQueue() {
        Map<String, Object> queueArguments = getQueueParams(weeklyIterationQueueTtl, iterationQueueName, iterationExchange);
        return new Queue(weeklyIterationQueueName, true, false, false, queueArguments);
    }

    @Bean
    public Queue monthlyIterationQueue() {
        Map<String, Object> queueArguments = getQueueParams(monthlyIterationQueueTtl, iterationQueueName, iterationExchange);
        return new Queue(monthlyIterationQueueName, true, false, false, queueArguments);
    }

    @Bean
    public DirectExchange iterationExchange() {
        return new DirectExchange(iterationExchange);
    }

    @Bean
    public DirectExchange delayedIterationExchange() {
        return new DirectExchange(delayedIterationExchange);
    }


    @Bean
    Binding iterationQueueBinding() {
        return BindingBuilder.bind(iterationQueue()).to(iterationExchange()).with(iterationQueueName);
    }

    @Bean
    Binding oneMinuteIterationQueueBinding() {
        return BindingBuilder.bind(oneMinuteIterationQueue()).to(delayedIterationExchange()).with(oneMinuteIterationQueueName);
    }

    @Bean
    Binding threeMinutesIterationQueueBinding() {
        return BindingBuilder.bind(threeMinutesIterationQueue()).to(delayedIterationExchange()).with(threeMinutesIterationQueueName);
    }

    @Bean
    Binding fiveMinutesIterationQueueBinding() {
        return BindingBuilder.bind(fiveMinutesIterationQueue()).to(delayedIterationExchange()).with(fiveMinutesIterationQueueName);
    }

    @Bean
    Binding fifteenMinutesIterationQueueBinding() {
        return BindingBuilder.bind(fifteenMinutesIterationQueue()).to(delayedIterationExchange()).with(fifteenMinutesIterationQueueName);
    }

    @Bean
    Binding halfHourlyIterationQueueBinding() {
        return BindingBuilder.bind(halfHourlyIterationQueue()).to(delayedIterationExchange()).with(halfHourlyIterationQueueName);
    }

    @Bean
    Binding oneHourIterationQueueBinding() {
        return BindingBuilder.bind(oneHourIterationQueue()).to(delayedIterationExchange()).with(oneHourIterationQueueName);
    }

    @Bean
    Binding twoHourlyIterationQueueBinding() {
        return BindingBuilder.bind(twoHourlyIterationQueue()).to(delayedIterationExchange()).with(twoHourlyIterationQueueName);
    }

    @Bean
    Binding fourHourlyIterationQueueBinding() {
        return BindingBuilder.bind(fourHourlyIterationQueue()).to(delayedIterationExchange()).with(fourHourlyIterationQueueName);
    }

    @Bean
    Binding sixHourlyIterationQueueBinding() {
        return BindingBuilder.bind(sixHourlyIterationQueue()).to(delayedIterationExchange()).with(sixHourlyIterationQueueName);
    }

    @Bean
    Binding eightHourlyIterationQueueBinding() {
        return BindingBuilder.bind(eightHourlyIterationQueue()).to(delayedIterationExchange()).with(eightHourlyIterationQueueName);
    }

    @Bean
    Binding twelveHourlyIterationQueueBinding() {
        return BindingBuilder.bind(twelveHourlyIterationQueue()).to(delayedIterationExchange()).with(twelveHourlyIterationQueueName);
    }

    @Bean
    Binding dailyIterationQueueBinding() {
        return BindingBuilder.bind(dailyIterationQueue()).to(delayedIterationExchange()).with(dailyIterationQueueName);
    }

    @Bean
    Binding threeDailyIterationQueueBinding() {
        return BindingBuilder.bind(threeDailyIterationQueue()).to(delayedIterationExchange()).with(threeDailyIterationQueueName);
    }

    @Bean
    Binding weeklyIterationQueueBinding() {
        return BindingBuilder.bind(weeklyIterationQueue()).to(delayedIterationExchange()).with(weeklyIterationQueueName);
    }

    @Bean
    Binding monthlyIterationQueueBinding() {
        return BindingBuilder.bind(monthlyIterationQueue()).to(delayedIterationExchange()).with(monthlyIterationQueueName);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        ObjectMapper objectMapper = new ObjectMapper();
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public ConnectionFactory connectionFactory() {
        CachingConnectionFactory connectionFactory = new CachingConnectionFactory();
        connectionFactory.setVirtualHost(virtualHost);
        connectionFactory.setHost(host);
        connectionFactory.setPort(port);
        connectionFactory.setUsername(username);
        connectionFactory.setPassword(password);
        return connectionFactory;
    }

    @Bean
    public RabbitTemplate profitAndLossQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(profitAndLossQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean
    public RabbitTemplate iterationQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(iterationQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean(name = "candleStickImporterQueueClient")
    public RabbitTemplate candleStickImporterQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(candleStickImporterQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean(name = "oneMinuteIterationQueueClient")
    public RabbitTemplate oneMinuteIterationQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(oneMinuteIterationQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean(name = "threeMinutesIterationQueueClient")
    public RabbitTemplate threeMinutesIterationQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(threeMinutesIterationQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean(name = "fiveMinutesIterationQueueClient")
    public RabbitTemplate fiveMinutesIterationQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(fiveMinutesIterationQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean(name = "fifteenMinutesIterationQueueClient")
    public RabbitTemplate fifteenMinutesIterationQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(fifteenMinutesIterationQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean(name = "halfHourlyIterationQueueClient")
    public RabbitTemplate halfHourlyIterationQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(halfHourlyIterationQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean(name = "oneHourIterationQueueClient")
    public RabbitTemplate oneHourIterationQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(oneHourIterationQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean(name = "twoHourlyIterationQueueClient")
    public RabbitTemplate twoHourlyIterationQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(twoHourlyIterationQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean(name = "fourHourlyIterationQueueClient")
    public RabbitTemplate fourHourlyIterationQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(fourHourlyIterationQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean(name = "sixHourlyIterationQueueClient")
    public RabbitTemplate sixHourlyIterationQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(sixHourlyIterationQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean(name = "eightHourlyIterationQueueClient")
    public RabbitTemplate eightHourlyIterationQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(eightHourlyIterationQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean(name = "twelveHourlyIterationQueueClient")
    public RabbitTemplate twelveHourlyIterationQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(twelveHourlyIterationQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean(name = "dailyIterationQueueClient")
    public RabbitTemplate dailyIterationQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(dailyIterationQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean(name = "threeDailyIterationQueueClient")
    public RabbitTemplate threeDailyIterationQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(threeDailyIterationQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean(name = "weeklyIterationQueueClient")
    public RabbitTemplate weeklyIterationQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(weeklyIterationQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean(name = "monthlyIterationQueueClient")
    public RabbitTemplate monthlyIterationQueueClient(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setRoutingKey(monthlyIterationQueueName);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean
    public AmqpAdmin amqpAdmin() {
        return new RabbitAdmin(connectionFactory());
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory() {
        final SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory());
        factory.setMessageConverter(jsonMessageConverter());
        factory.setPrefetchCount(0);
        factory.setConcurrentConsumers(50);
        factory.setMaxConcurrentConsumers(50);
        factory.setErrorHandler(errorHandler());
        return factory;
    }

    @Bean(name = "profitAndLossListenerContainerFactory")
    public SimpleRabbitListenerContainerFactory profitAndLossListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        factory.setErrorHandler(customErrorHandler());
        return factory;
    }

    @Bean
    public ErrorHandler customErrorHandler() {
        return new ConditionalRejectingErrorHandler(new CustomFatalExceptionStrategy());
    }

    @Log4j2
    public static class CustomFatalExceptionStrategy extends ConditionalRejectingErrorHandler.DefaultExceptionStrategy {
        @Override
        public boolean isFatal(Throwable t) {
            log.warn("Error managed from  Profit&Loss listener: {}", t.getMessage());
            return false;
        }
    }

    @Bean
    public ErrorHandler errorHandler() {
        return new ConditionalRejectingErrorHandler(new MyFatalExceptionStrategy());
    }

    public static class MyFatalExceptionStrategy extends ConditionalRejectingErrorHandler.DefaultExceptionStrategy {

        private final Logger logger = LogManager.getLogger(getClass());

        @Override
        public boolean isFatal(Throwable t) {
            if (t instanceof ListenerExecutionFailedException) {
                ListenerExecutionFailedException lefe = (ListenerExecutionFailedException) t;
                logger.error("Failed to process inbound message from queue "
                        + lefe.getFailedMessage().getMessageProperties().getConsumerQueue()
                        + "; failed message: " + lefe.getFailedMessage(), t);
            }
            return super.isFatal(t);
        }
    }
}
