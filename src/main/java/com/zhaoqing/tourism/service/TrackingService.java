package com.zhaoqing.tourism.service;

import com.zhaoqing.tourism.entity.VisitLog;
import com.zhaoqing.tourism.repository.AttractionRepository;
import com.zhaoqing.tourism.repository.VisitLogRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 异步埋点服务：景点浏览量累加与用户足迹记录，避免阻塞主请求。
 */
@Service
public class TrackingService {

    private final AttractionRepository attractionRepository;
    private final VisitLogRepository visitLogRepository;

    public TrackingService(AttractionRepository attractionRepository, VisitLogRepository visitLogRepository) {
        this.attractionRepository = attractionRepository;
        this.visitLogRepository = visitLogRepository;
    }

    @Async("taskExecutor")
    @Transactional
    public void recordVisit(Long attractionId, Long userId, String sessionId) {
        attractionRepository.findById(attractionId).ifPresent(spot -> {
            spot.setViewCount((spot.getViewCount() == null ? 0 : spot.getViewCount()) + 1);
            attractionRepository.save(spot);
        });
        VisitLog log = new VisitLog();
        log.setAttractionId(attractionId);
        log.setUserId(userId);
        log.setSessionId(sessionId);
        visitLogRepository.save(log);
    }
}
