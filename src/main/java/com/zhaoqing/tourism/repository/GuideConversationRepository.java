package com.zhaoqing.tourism.repository;

import com.zhaoqing.tourism.entity.GuideConversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GuideConversationRepository extends JpaRepository<GuideConversation, Long> {
    List<GuideConversation> findBySessionIdOrderByCreatedAtAsc(String sessionId);
    List<GuideConversation> findByUserIdOrderByCreatedAtDesc(Long userId);
    long countByIntent(String intent);
}
