package com.zhaoqing.tourism.repository;

import com.zhaoqing.tourism.entity.UserFavorite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserFavoriteRepository extends JpaRepository<UserFavorite, Long> {
    List<UserFavorite> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<UserFavorite> findByUserIdAndAttractionId(Long userId, Long attractionId);
    boolean existsByUserIdAndAttractionId(Long userId, Long attractionId);
    long countByAttractionId(Long attractionId);
    void deleteByUserIdAndAttractionId(Long userId, Long attractionId);
}
