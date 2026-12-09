package com.example.stocktake.web;

import com.example.stocktake.domain.InventoryRepository;
import com.example.stocktake.web.dto.InventoryResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class InventoryController {

    private final InventoryRepository inventoryRepository;

    public InventoryController(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @GetMapping("/inventory")
    public InventoryResponse getInventory() {
        List<InventoryResponse.Item> items = inventoryRepository.findAll().stream()
                .map(item -> new InventoryResponse.Item(item.itemCode(), item.itemName(), item.systemQuantity()))
                .toList();
        return new InventoryResponse(InventoryRepository.AREA_NAME, items);
    }
}
