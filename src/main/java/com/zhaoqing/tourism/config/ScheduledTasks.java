package com.zhaoqing.tourism.config;

import com.zhaoqing.tourism.service.AttractionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledTasks {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTasks.class);
    private final AttractionService attractionService;

    public ScheduledTasks(AttractionService attractionService) {
        this.attractionService = attractionService;
    }

    /** 每 10 分钟刷新一次热门景点缓存，体现定时任务与缓存协同 */
    @Scheduled(fixedDelay = 600000, initialDelay = 60000)
    public void refreshHotAttractions() {
        attractionService.refreshHotCache();
        log.info("[定时任务] 已刷新热门景点缓存");
    }
}
