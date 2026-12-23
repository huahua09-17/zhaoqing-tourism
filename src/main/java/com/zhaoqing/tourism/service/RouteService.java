package com.zhaoqing.tourism.service;

import com.zhaoqing.tourism.entity.RouteSpot;
import com.zhaoqing.tourism.entity.TravelRoute;
import com.zhaoqing.tourism.repository.RouteSpotRepository;
import com.zhaoqing.tourism.repository.TravelRouteRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RouteService {

    private final TravelRouteRepository routeRepository;
    private final RouteSpotRepository routeSpotRepository;

    public RouteService(TravelRouteRepository routeRepository, RouteSpotRepository routeSpotRepository) {
        this.routeRepository = routeRepository;
        this.routeSpotRepository = routeSpotRepository;
    }

    @Cacheable(value = "routes", key = "'all'")
    @Transactional(readOnly = true)
    public List<TravelRoute> findAll() {
        return routeRepository.findAll();
    }

    @Cacheable(value = "routes", key = "'detail:' + #id")
    @Transactional(readOnly = true)
    public TravelRoute findById(Long id) {
        return routeRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<RouteSpot> spotsOf(Long routeId) {
        return routeSpotRepository.findByRouteIdOrderByDayNoAscSortNoAsc(routeId);
    }

    @CacheEvict(value = "routes", allEntries = true)
    @Transactional
    public TravelRoute save(TravelRoute route) {
        return routeRepository.save(route);
    }

    @CacheEvict(value = "routes", allEntries = true)
    @Transactional
    public void delete(Long id) {
        routeSpotRepository.deleteByRouteId(id);
        routeRepository.deleteById(id);
    }
}
