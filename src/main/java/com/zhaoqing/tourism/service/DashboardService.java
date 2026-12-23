package com.zhaoqing.tourism.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.zhaoqing.tourism.entity.Attraction;
import com.zhaoqing.tourism.entity.SysMessageLog;
import com.zhaoqing.tourism.repository.*;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final SysUserRepository userRepository;
    private final AttractionRepository attractionRepository;
    private final TravelRouteRepository routeRepository;
    private final TourBookingRepository bookingRepository;
    private final AttractionCommentRepository commentRepository;
    private final GuideConversationRepository conversationRepository;
    private final SysMessageLogRepository messageLogRepository;
    private final ShopProductRepository shopProductRepository;
    private final ShopService shopService;
    private final CacheManager cacheManager;

    public DashboardService(SysUserRepository userRepository,
                            AttractionRepository attractionRepository,
                            TravelRouteRepository routeRepository,
                            TourBookingRepository bookingRepository,
                            AttractionCommentRepository commentRepository,
                            GuideConversationRepository conversationRepository,
                            SysMessageLogRepository messageLogRepository,
                            ShopProductRepository shopProductRepository,
                            ShopService shopService,
                            CacheManager cacheManager) {
        this.userRepository = userRepository;
        this.attractionRepository = attractionRepository;
        this.routeRepository = routeRepository;
        this.bookingRepository = bookingRepository;
        this.commentRepository = commentRepository;
        this.conversationRepository = conversationRepository;
        this.messageLogRepository = messageLogRepository;
        this.shopProductRepository = shopProductRepository;
        this.shopService = shopService;
        this.cacheManager = cacheManager;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> overview() {
        Map<String, Object> model = new LinkedHashMap<>();
        model.put("userCount", userRepository.countAllUsers());
        model.put("attractionCount", attractionRepository.count());
        model.put("routeCount", routeRepository.count());
        model.put("bookingCount", bookingRepository.count());
        model.put("pendingBookingCount", bookingRepository.countByStatus("PENDING"));
        model.put("commentCount", commentRepository.count());
        model.put("pendingCommentCount", commentRepository.countByStatus("PENDING"));
        model.put("conversationCount", conversationRepository.count());
        model.put("productCount", shopProductRepository.count());
        model.put("shopOrderCount", shopService.orderCount());
        model.put("shopSalesTotal", shopService.salesTotal());
        model.put("messageTotal", messageLogRepository.count());
        model.put("messageProcessed", messageLogRepository.countByStatus("PROCESSED"));
        model.put("messageFailed", messageLogRepository.countByStatus("FAILED"));
        model.put("recentMessages", messageLogRepository.findTop20ByOrderByCreatedAtDesc());

        Map<String, Map<String, Object>> cacheStats = new LinkedHashMap<>();
        for (String name : cacheManager.getCacheNames()) {
            org.springframework.cache.Cache cache = cacheManager.getCache(name);
            if (cache instanceof CaffeineCache caffeineCache) {
                Cache<Object, Object> nativeCache = caffeineCache.getNativeCache();
                com.github.benmanes.caffeine.cache.stats.CacheStats stats = nativeCache.stats();
                Map<String, Object> stat = new LinkedHashMap<>();
                stat.put("hitCount", stats.hitCount());
                stat.put("missCount", stats.missCount());
                stat.put("hitRate", String.format("%.1f%%", stats.hitRate() * 100));
                stat.put("size", nativeCache.estimatedSize());
                stat.put("evictionCount", stats.evictionCount());
                cacheStats.put(name, stat);
            }
        }
        model.put("cacheStats", cacheStats);
        long totalHits = cacheStats.values().stream()
                .mapToLong(m -> ((Number) m.get("hitCount")).longValue()).sum();
        model.put("cacheHitTotal", totalHits);
        return model;
    }

    @Transactional(readOnly = true)
    public List<Attraction> topAttractions() {
        return attractionRepository.findTop5ByOrderByViewCountDesc();
    }
}
