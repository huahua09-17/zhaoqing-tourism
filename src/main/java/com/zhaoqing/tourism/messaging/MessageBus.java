package com.zhaoqing.tourism.messaging;

/**
 * 消息总线抽象：默认使用内嵌消息代理（无需外部中间件即可运行），
 * 提供内嵌实现与可替换的外部代理接口。
 */
public interface MessageBus {
    void publish(String topic, String payload);
}
