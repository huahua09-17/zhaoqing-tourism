package com.zhaoqing.tourism.messaging;

/**
 * 消息总线抽象：默认使用内嵌消息代理（无需外部中间件即可运行），
 * 激活 rabbitmq Profile 后切换为 RabbitMQ 实现。
 */
public interface MessageBus {
    void publish(String topic, String payload);
}
