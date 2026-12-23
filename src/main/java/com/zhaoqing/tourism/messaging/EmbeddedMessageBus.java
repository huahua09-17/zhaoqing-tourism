package com.zhaoqing.tourism.messaging;

import com.zhaoqing.tourism.entity.SysMessageLog;
import com.zhaoqing.tourism.repository.SysMessageLogRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 内嵌轻量级消息代理（发布/订阅 + 异步消费 + 消息落库可观测）：
 * 保证测试老师无需安装 RabbitMQ 即可完整体验消息中间件机制。
 */
@Component
@ConditionalOnProperty(name = "app.messaging.mode", havingValue = "embedded", matchIfMissing = true)
public class EmbeddedMessageBus implements MessageBus {

    private final ApplicationEventPublisher eventPublisher;
    private final SysMessageLogRepository messageLogRepository;

    public EmbeddedMessageBus(ApplicationEventPublisher eventPublisher,
                              SysMessageLogRepository messageLogRepository) {
        this.eventPublisher = eventPublisher;
        this.messageLogRepository = messageLogRepository;
    }

    @Override
    @Transactional
    public void publish(String topic, String payload) {
        String messageId = "MSG-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        SysMessageLog log = new SysMessageLog();
        log.setMessageId(messageId);
        log.setTopic(topic);
        log.setPayload(payload.length() > 2000 ? payload.substring(0, 2000) : payload);
        log.setStatus("SENT");
        log.setCreatedAt(LocalDateTime.now());
        messageLogRepository.save(log);
        eventPublisher.publishEvent(new DomainMessageEvent(messageId, topic, payload));
    }
}
