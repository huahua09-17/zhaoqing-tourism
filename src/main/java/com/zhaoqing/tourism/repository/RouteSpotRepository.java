package com.zhaoqing.tourism.repository;

import com.zhaoqing.tourism.entity.RouteSpot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RouteSpotRepository extends JpaRepository<RouteSpot, Long> {
    List<RouteSpot> findByRouteIdOrderByDayNoAscSortNoAsc(Long routeId);
    void deleteByRouteId(Long routeId);
}
