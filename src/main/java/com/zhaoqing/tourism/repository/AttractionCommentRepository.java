package com.zhaoqing.tourism.repository;

import com.zhaoqing.tourism.entity.AttractionComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttractionCommentRepository extends JpaRepository<AttractionComment, Long> {
    List<AttractionComment> findByAttractionIdAndStatusOrderByCreatedAtDesc(Long attractionId, String status);
    List<AttractionComment> findByStatusOrderByCreatedAtDesc(String status);
    List<AttractionComment> findByUserIdOrderByCreatedAtDesc(Long userId);
    long countByStatus(String status);
}
