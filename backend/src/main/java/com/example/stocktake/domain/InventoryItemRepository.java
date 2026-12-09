package com.example.stocktake.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {

    /**
     * 一次 JOIN FETCH 取出器具及其所属区域，避免逐条懒加载。
     */
    @Query("select i from InventoryItem i join fetch i.area order by i.id asc")
    List<InventoryItem> findAllWithArea();
}
