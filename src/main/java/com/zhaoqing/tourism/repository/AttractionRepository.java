package com.zhaoqing.tourism.repository;

import com.zhaoqing.tourism.entity.Attraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AttractionRepository extends JpaRepository<Attraction, Long> {

    Optional<Attraction> findByName(String name);

    @Query("select a from Attraction a where " +
            "(:keyword is null or :keyword = '' or a.name like %:keyword% or a.summary like %:keyword% or a.tags like %:keyword% or a.district like %:keyword%) " +
            "and (:category is null or :category = '' or a.category = :category) " +
            "and (:district is null or :district = '' or a.district = :district)")
    List<Attraction> search(@Param("keyword") String keyword,
                            @Param("category") String category,
                            @Param("district") String district);

    List<Attraction> findByFeaturedTrueOrderByViewCountDesc();
    List<Attraction> findTop6ByOrderByViewCountDesc();
    List<Attraction> findTop3ByOrderByViewCountDesc();
    List<Attraction> findTop5ByOrderByViewCountDesc();
    long countByCategory(String category);
}
