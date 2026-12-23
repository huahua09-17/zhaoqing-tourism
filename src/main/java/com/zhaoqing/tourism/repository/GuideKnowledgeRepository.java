package com.zhaoqing.tourism.repository;

import com.zhaoqing.tourism.entity.GuideKnowledge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GuideKnowledgeRepository extends JpaRepository<GuideKnowledge, Long> {
    List<GuideKnowledge> findAllByOrderByHitCountDesc();
    List<GuideKnowledge> findByCategory(String category);
}
