package com.zhaoqing.tourism.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.UUID;

@Configuration
@Profile("rabbitmq")
@ConditionalOnProperty(name = "app.messaging.mode", havingValue = "rabbitmq")
public class RabbitConfig {

    @Bean
    public TopicExchange tourismExchange() {
        return new TopicExchange(RabbitMessageBus.EXCHANGE, true, false);
    }

    @Bean
    public Queue tourismQueue() {
        return new Queue(RabbitMessageBus.QUEUE, true);
    }

    @Bean
    public Binding tourismBinding(Queue tourismQueue, TopicExchange tourismExchange) {
        return BindingBuilder.bind(tourismQueue).to(tourismExchange).with("#");
    }

    @RabbitListener(queues = RabbitMessageBus.QUEUE)
    public void bridge(String payload, ApplicationEventPublisher publisher) {
        String messageId = "RMQ-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        publisher.publishEvent(new DomainMessageEvent(messageId, "rabbitmq.bridge", payload));
    }
}
