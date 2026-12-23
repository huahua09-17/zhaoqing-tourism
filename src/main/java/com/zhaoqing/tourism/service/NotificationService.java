package com.zhaoqing.tourism.service;

import com.zhaoqing.tourism.entity.Notification;
import com.zhaoqing.tourism.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public List<Notification> listByUser(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public void markAllRead(Long userId) {
        for (Notification notice : notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)) {
            if (!Boolean.TRUE.equals(notice.getRead())) {
                notice.setRead(true);
                notificationRepository.save(notice);
            }
        }
    }
}
