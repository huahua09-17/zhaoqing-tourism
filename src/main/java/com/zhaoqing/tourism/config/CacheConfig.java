package com.zhaoqing.tourism.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * 启用 Spring Cache + Caffeine 本地缓存（配置见 application.yml）。
 */
@Configuration
@EnableCaching
public class CacheConfig {
}
