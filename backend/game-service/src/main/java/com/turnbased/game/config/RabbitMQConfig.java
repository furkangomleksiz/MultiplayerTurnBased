package com.turnbased.game.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ configuration
 * Creates queues and exchanges for game events
 */
@Configuration
public class RabbitMQConfig {
    
    @Bean
    public FanoutExchange matchExchange() {
        return new FanoutExchange("match-exchange");
    }
    
    @Bean
    public FanoutExchange gameExchange() {
        return new FanoutExchange("game-exchange");
    }
    
    @Bean
    public Queue matchCreatedQueue() {
        return new Queue("match-created-queue", true);
    }
    
    @Bean
    public Binding matchCreatedBinding() {
        return BindingBuilder.bind(matchCreatedQueue()).to(matchExchange());
    }
    
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        // Trust all packages for deserialization (development only)
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }
    
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}

