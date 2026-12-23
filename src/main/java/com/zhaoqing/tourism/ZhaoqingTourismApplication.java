package com.zhaoqing.tourism;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * 肇庆文旅 · 山水砚都 —— Spring Boot 应用入口
 * 《Web应用开发综合实践》课程考查作品 | 设计者：何宇华
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class ZhaoqingTourismApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZhaoqingTourismApplication.class, args);
    }
}
