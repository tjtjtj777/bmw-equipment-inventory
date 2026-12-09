package com.example.stocktake.domain;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 内置示例库存（无数据库，重启恢复初始值）。
 */
@Component
public class InventoryRepository {

    public static final String AREA_NAME = "器具暂存区";

    private final List<InventoryItem> items = List.of(
            new InventoryItem("BIN-001", "小型周转箱", 100),
            new InventoryItem("BIN-002", "标准托盘", 40),
            new InventoryItem("BIN-003", "可折叠容器", 0)
    );

    public List<InventoryItem> findAll() {
        return items;
    }
}
