package com.zhaoqing.tourism.repository;

import com.zhaoqing.tourism.entity.TourBooking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TourBookingRepository extends JpaRepository<TourBooking, Long> {
    List<TourBooking> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<TourBooking> findAllByOrderByCreatedAtDesc();
    long countByStatus(String status);
}
