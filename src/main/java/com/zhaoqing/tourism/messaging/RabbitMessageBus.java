package com.zhaoqing.tourism.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ 消息发布器：启用 rabbitmq Profile 后替换默认内嵌消息代理。
 */
@Component
@Profile("rabbitmq")
@ConditionalOnProperty(name = "app.messaging.mode", havingValue = "rabbitmq")
public class RabbitMessageBus implements MessageBus {

    public static final String EXCHANGE = "zhaoqing.tourism.events";
    public static final String QUEUE = "zhaoqing.tourism.queue";

    private final RabbitTemplate rabbitTemplate;

    public RabbitMessageBus(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publish(String topic, String payload) {
        rabbitTemplate.convertAndSend(EXCHANGE, topic, payload);
    }
}
