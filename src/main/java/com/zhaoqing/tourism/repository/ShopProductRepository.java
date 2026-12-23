package com.zhaoqing.tourism.repository;

import com.zhaoqing.tourism.entity.ShopProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ShopProductRepository extends JpaRepository<ShopProduct, Long> {

    List<ShopProduct> findByStatusOrderBySalesDesc(String status);

    List<ShopProduct> findByCategoryAndStatusOrderBySalesDesc(String category, String status);

    List<ShopProduct> findTop4ByStatusOrderBySalesDesc(String status);

    @Query("select p from ShopProduct p where p.status = 'ACTIVE' and (" +
           "lower(p.name) like lower(concat('%', :kw, '%')) or " +
           "lower(p.summary) like lower(concat('%', :kw, '%')) or " +
           "lower(p.description) like lower(concat('%', :kw, '%')) or " +
           "lower(p.origin) like lower(concat('%', :kw, '%'))) order by p.sales desc")
    List<ShopProduct> search(@Param("kw") String kw);
}
