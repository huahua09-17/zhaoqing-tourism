package com.zhaoqing.tourism.service;

import com.zhaoqing.tourism.entity.Attraction;
import com.zhaoqing.tourism.repository.AttractionRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class AttractionService {

    private final AttractionRepository attractionRepository;

    public AttractionService(AttractionRepository attractionRepository) {
        this.attractionRepository = attractionRepository;
    }

    @Cacheable(value = "attractions", key = "'all'")
    @Transactional(readOnly = true)
    public List<Attraction> findAll() {
        return attractionRepository.findAll();
    }

    @Cacheable(value = "attractions", key = "'detail:' + #id")
    @Transactional(readOnly = true)
    public Attraction findById(Long id) {
        return attractionRepository.findById(id).orElse(null);
    }

    @Cacheable(value = "attractions", key = "'search:' + #keyword + ':' + #category + ':' + #district")
    @Transactional(readOnly = true)
    public List<Attraction> search(String keyword, String category, String district) {
        return attractionRepository.search(
                keyword == null || keyword.isBlank() ? null : keyword.trim(),
                category == null || category.isBlank() ? null : category.trim(),
                district == null || district.isBlank() ? null : district.trim());
    }

    @Cacheable(value = "attractions", key = "'featured'")
    @Transactional(readOnly = true)
    public List<Attraction> featured() {
        return attractionRepository.findByFeaturedTrueOrderByViewCountDesc();
    }

    @Cacheable(value = "attractions", key = "'hot'")
    @Transactional(readOnly = true)
    public List<Attraction> hot(int limit) {
        List<Attraction> all = attractionRepository.findAll();
        all.sort(Comparator.comparing(Attraction::getViewCount, Comparator.nullsLast(Comparator.reverseOrder())));
        return all.subList(0, Math.min(limit, all.size()));
    }

    @CacheEvict(value = "attractions", allEntries = true)
    @Transactional
    public Attraction save(Attraction attraction) {
        return attractionRepository.save(attraction);
    }

    @CacheEvict(value = "attractions", allEntries = true)
    @Transactional
    public void delete(Long id) {
        attractionRepository.deleteById(id);
    }

    @CacheEvict(value = "attractions", allEntries = true)
    @Transactional
    public void refreshHotCache() {
        // 定时刷新热点景点缓存，保持数据新鲜
    }
}
