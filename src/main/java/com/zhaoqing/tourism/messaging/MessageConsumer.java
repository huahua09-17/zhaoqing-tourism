package com.zhaoqing.tourism.messaging;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhaoqing.tourism.entity.Notification;
import com.zhaoqing.tourism.entity.SysMessageLog;
import com.zhaoqing.tourism.repository.NotificationRepository;
import com.zhaoqing.tourism.repository.SysMessageLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 异步消息消费者：处理预约、评论、导游对话、注册等主题事件，
 * 生成站内通知并回写消息日志状态，实现业务解耦。
 */
@Component
@ConditionalOnProperty(name = "app.messaging.mode", havingValue = "embedded", matchIfMissing = true)
public class MessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(MessageConsumer.class);

    private final SysMessageLogRepository messageLogRepository;
    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper;

    public MessageConsumer(SysMessageLogRepository messageLogRepository,
                           NotificationRepository notificationRepository,
                           ObjectMapper objectMapper) {
        this.messageLogRepository = messageLogRepository;
        this.notificationRepository = notificationRepository;
        this.objectMapper = objectMapper;
    }

    @Async("taskExecutor")
    @EventListener
    @Transactional
    public void onMessage(DomainMessageEvent event) {
        try {
            Map<String, Object> data = objectMapper.readValue(event.payload(), new TypeReference<>() {});
            Long userId = data.get("userId") instanceof Number n ? n.longValue() : null;
            String title = null;
            String content = null;
            String type = "SYSTEM";

            switch (event.topic()) {
                case "booking.created" -> {
                    title = "预约提交成功";
                    content = "您的行程预约 " + data.get("bookingNo") + " 已提交，工作人员将尽快确认。";
                    type = "BOOKING";
                }
                case "booking.confirmed" -> {
                    title = "预约已确认";
                    content = "您的行程预约 " + data.get("bookingNo") + " 已确认，祝您砚都之旅愉快！";
                    type = "BOOKING";
                }
                case "comment.created" -> {
                    title = "评论发表成功";
                    content = "感谢分享！您对「" + data.get("spotName") + "」的评论已发布，审核通过后将对其他游客可见。";
                    type = "COMMENT";
                }
                case "guide.chat" -> {
                    title = "小庆已记录本次咨询";
                    content = "意图识别：" + data.get("intent") + "。您可以随时在「我的」中回看对话记录。";
                    type = "GUIDE";
                }
                case "user.registered" -> {
                    title = "欢迎加入肇庆文旅";
                    content = "欢迎 " + data.get("realName") + "！智能导游「小庆」已就绪，随时为您规划砚都行程。";
                    type = "SYSTEM";
                }
                case "shop.order.created" -> {
                    title = "商城下单成功";
                    content = "您的文旅商城订单 " + data.get("orderNo") + "（合计 ¥" + data.get("totalAmount") + "）已支付，我们将尽快为您发货。";
                    type = "SHOP";
                }
                case "shop.order.updated" -> {
                    title = "商城订单状态更新";
                    content = "您的文旅商城订单 " + data.get("orderNo") + " 状态已更新为「" + data.get("status") + "」。";
                    type = "SHOP";
                }
                default -> log.debug("未匹配消费者主题：{}", event.topic());
            }

            if (userId != null && title != null) {
                Notification notice = new Notification();
                notice.setUserId(userId);
                notice.setTitle(title);
                notice.setContent(content);
                notice.setType(type);
                notice.setRead(false);
                notice.setCreatedAt(LocalDateTime.now());
                notificationRepository.save(notice);
            }

            messageLogRepository.findByMessageId(event.messageId()).ifPresent(record -> {
                record.setStatus("PROCESSED");
                record.setConsumer("MessageConsumer@" + Thread.currentThread().getName());
                record.setProcessedAt(LocalDateTime.now());
                messageLogRepository.save(record);
            });
            log.info("[MQ] 已消费消息 {} topic={}", event.messageId(), event.topic());
        } catch (Exception ex) {
            log.error("[MQ] 消息消费失败 messageId={}", event.messageId(), ex);
            messageLogRepository.findByMessageId(event.messageId()).ifPresent(record -> {
                record.setStatus("FAILED");
                record.setConsumer(ex.getMessage() == null ? "error" : ex.getMessage().substring(0, Math.min(100, ex.getMessage().length())));
                messageLogRepository.save(record);
            });
        }
    }
}
