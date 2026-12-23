package com.zhaoqing.tourism.repository;

import com.zhaoqing.tourism.entity.VisitLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VisitLogRepository extends JpaRepository<VisitLog, Long> {
    List<VisitLog> findTop20ByUserIdOrderByCreatedAtDesc(Long userId);
    long countByAttractionId(Long attractionId);
}
