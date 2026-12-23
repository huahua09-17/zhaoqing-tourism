package com.zhaoqing.tourism.messaging;

public record DomainMessageEvent(String messageId, String topic, String payload) {
}
