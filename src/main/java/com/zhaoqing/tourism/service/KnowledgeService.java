package com.zhaoqing.tourism.service;

import com.zhaoqing.tourism.entity.GuideKnowledge;
import com.zhaoqing.tourism.repository.GuideKnowledgeRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KnowledgeService {

    private final GuideKnowledgeRepository repository;

    public KnowledgeService(GuideKnowledgeRepository repository) {
        this.repository = repository;
    }

    @CacheEvict(value = "guideKnowledge", allEntries = true)
    @Transactional
    public GuideKnowledge save(GuideKnowledge knowledge) {
        return repository.save(knowledge);
    }

    @CacheEvict(value = "guideKnowledge", allEntries = true)
    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
