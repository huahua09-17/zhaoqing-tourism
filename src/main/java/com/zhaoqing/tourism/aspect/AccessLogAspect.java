package com.zhaoqing.tourism.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.atomic.AtomicLong;

/**
 * AOP 访问日志与性能统计切面：记录控制器响应耗时，用于系统监控面板。
 */
@Aspect
@Component
public class AccessLogAspect {

    private static final Logger log = LoggerFactory.getLogger(AccessLogAspect.class);
    private final AtomicLong requestCount = new AtomicLong();
    private final AtomicLong totalMillis = new AtomicLong();

    @Around("within(com.zhaoqing.tourism.controller..*) && !execution(* com.zhaoqing.tourism.controller.GuideController.ask(..))")
    public Object logRequest(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return joinPoint.proceed();
        } finally {
            long elapsed = System.currentTimeMillis() - start;
            requestCount.incrementAndGet();
            totalMillis.addAndGet(elapsed);
            var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                log.debug("[AOP] {} {} -> {}ms", attrs.getRequest().getMethod(),
                        attrs.getRequest().getRequestURI(), elapsed);
            }
        }
    }

    public long getRequestCount() { return requestCount.get(); }
    public double getAvgMillis() {
        long count = requestCount.get();
        return count == 0 ? 0 : (double) totalMillis.get() / count;
    }
}
