package com.example.stocktake.service;

import com.example.stocktake.domain.InventoryItem;
import com.example.stocktake.domain.InventoryItemRepository;
import com.example.stocktake.web.dto.InventoryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {

    private final InventoryItemRepository inventoryItemRepository;

    public InventoryService(InventoryItemRepository inventoryItemRepository) {
        this.inventoryItemRepository = inventoryItemRepository;
    }

    @Transactional(readOnly = true)
    public InventoryResponse getInventory() {
        List<InventoryItem> items = loadItems();
        List<InventoryResponse.Item> itemDtos = items.stream()
                .map(item -> new InventoryResponse.Item(
                        item.getItemCode(), item.getItemName(), item.getSystemQuantity()))
                .toList();
        return new InventoryResponse(areaNameOf(items), itemDtos);
    }

    List<InventoryItem> loadItems() {
        List<InventoryItem> items = inventoryItemRepository.findAllWithArea();
        if (items.isEmpty()) {
            throw new IllegalStateException("库存数据为空，请确认数据库初始化已完成（schema.sql / data.sql）");
        }
        return items;
    }

    static String areaNameOf(List<InventoryItem> items) {
        return items.get(0).getArea().getAreaName();
    }
}
