package com.zhaoqing.tourism.repository;

import com.zhaoqing.tourism.entity.SysMessageLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SysMessageLogRepository extends JpaRepository<SysMessageLog, Long> {
    Optional<SysMessageLog> findByMessageId(String messageId);
    List<SysMessageLog> findTop20ByOrderByCreatedAtDesc();
    long countByTopic(String topic);
    long countByStatus(String status);
}
