package com.zhaoqing.tourism.repository;

import com.zhaoqing.tourism.entity.TravelRoute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TravelRouteRepository extends JpaRepository<TravelRoute, Long> {
    List<TravelRoute> findByTheme(String theme);
}
