package com.zhaoqing.tourism.repository;

import com.zhaoqing.tourism.entity.ShopCart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShopCartRepository extends JpaRepository<ShopCart, Long> {

    List<ShopCart> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<ShopCart> findByUserIdAndProductId(Long userId, Long productId);

    void deleteByUserId(Long userId);
}
