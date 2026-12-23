package com.zhaoqing.tourism.service;

import com.zhaoqing.tourism.entity.Attraction;
import com.zhaoqing.tourism.entity.UserFavorite;
import com.zhaoqing.tourism.repository.AttractionRepository;
import com.zhaoqing.tourism.repository.UserFavoriteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FavoriteService {

    private final UserFavoriteRepository favoriteRepository;
    private final AttractionRepository attractionRepository;

    public FavoriteService(UserFavoriteRepository favoriteRepository, AttractionRepository attractionRepository) {
        this.favoriteRepository = favoriteRepository;
        this.attractionRepository = attractionRepository;
    }

    @Transactional(readOnly = true)
    public List<UserFavorite> listByUser(Long userId) {
        return favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public boolean isFavorite(Long userId, Long attractionId) {
        return userId != null && favoriteRepository.existsByUserIdAndAttractionId(userId, attractionId);
    }

    @Transactional
    public boolean toggle(Long userId, Long attractionId) {
        Attraction attraction = attractionRepository.findById(attractionId)
                .orElseThrow(() -> new IllegalArgumentException("景点不存在"));
        if (favoriteRepository.existsByUserIdAndAttractionId(userId, attractionId)) {
            favoriteRepository.deleteByUserIdAndAttractionId(userId, attractionId);
            return false;
        }
        UserFavorite favorite = new UserFavorite();
        favorite.setUserId(userId);
        favorite.setAttraction(attraction);
        favoriteRepository.save(favorite);
        return true;
    }
}
