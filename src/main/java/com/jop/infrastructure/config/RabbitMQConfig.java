package com.jop.infrastructure.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ Configuration
 * Configures connection factory, template, and message converters
 */
@Configuration
public class RabbitMQConfig {

    @Value("${spring.rabbitmq.host:localhost}")
    private String host;

    @Value("${spring.rabbitmq.port:5672}")
    private int port;

    @Value("${spring.rabbitmq.username:guest}")
    private String username;

    @Value("${spring.rabbitmq.password:guest}")
    private String password;

    @Value("${spring.rabbitmq.virtual-host:/}")
    private String virtualHost;

    /**
     * Connection factory for RabbitMQ
     */
    @Bean
    public ConnectionFactory connectionFactory() {
        CachingConnectionFactory factory = new CachingConnectionFactory();
        factory.setHost(host);
        factory.setPort(port);
        factory.setUsername(username);
        factory.setPassword(password);
        factory.setVirtualHost(virtualHost);
        
        // Connection pooling
        factory.setChannelCacheSize(25);
        factory.setConnectionCacheSize(5);
        
        // Publisher confirms for reliability
        factory.setPublisherConfirmType(CachingConnectionFactory.ConfirmType.CORRELATED);
        factory.setPublisherReturns(true);
        
        return factory;
    }

    /**
     * RabbitTemplate for sending messages
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        template.setMandatory(true);
        template.setChannelTransacted(true);
        
        // Timeout for sendAndReceive operations
        template.setReplyTimeout(30000);
        
        return template;
    }

    /**
     * JSON message converter
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * RabbitAdmin for declaring queues, exchanges, and bindings
     */
    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    /**
     * Default JOP events exchange
     */
    @Bean
    public TopicExchange jopEventsExchange() {
        return ExchangeBuilder
            .topicExchange("jop.events")
            .durable(true)
            .build();
    }

    /**
     * Default JOP commands exchange
     */
    @Bean
    public DirectExchange jopCommandsExchange() {
        return ExchangeBuilder
            .directExchange("jop.commands")
            .durable(true)
            .build();
    }

    /**
     * Dead letter exchange for failed messages
     */
    @Bean
    public FanoutExchange deadLetterExchange() {
        return ExchangeBuilder
            .fanoutExchange("jop.dlx")
            .durable(true)
            .build();
    }

    /**
     * Dead letter queue
     */
    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder
            .durable("jop.dead-letters")
            .build();
    }

    /**
     * Binding for dead letter queue
     */
    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder
            .bind(deadLetterQueue())
            .to(deadLetterExchange());
    }
}
