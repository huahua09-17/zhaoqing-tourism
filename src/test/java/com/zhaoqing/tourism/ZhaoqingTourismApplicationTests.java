package com.zhaoqing.tourism;

import com.zhaoqing.tourism.dto.GuideResponse;
import com.zhaoqing.tourism.service.GuideService;
import com.zhaoqing.tourism.service.AttractionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ZhaoqingTourismApplicationTests {

    @Autowired
    private AttractionService attractionService;

    @Autowired
    private GuideService guideService;

    @Test
    void contextLoadsAndDatabaseInitialized() {
        assertTrue(attractionService.findAll().size() >= 16, "应初始化至少 16 个肇庆景点");
        assertNotNull(attractionService.findById(1L));
        assertEquals("七星岩", attractionService.findById(1L).getName());
    }

    @Test
    void guideRecognizesSpotAndKnowledgeIntents() {
        GuideResponse spot = guideService.ask("七星岩门票多少钱？", "test-session", null);
        assertEquals("SPOT_DETAIL", spot.getIntent());
        assertNotNull(spot.getMatchedSpot());
        assertTrue(spot.getAnswer().contains("70"));

        GuideResponse knowledge = guideService.ask("肇庆有什么必吃美食？", "test-session", null);
        assertEquals("KNOWLEDGE", knowledge.getIntent());
        assertTrue(knowledge.getAnswer().contains("裹蒸粽"));

        GuideResponse greeting = guideService.ask("你好", "test-session", null);
        assertEquals("GREETING", greeting.getIntent());
    }
}
