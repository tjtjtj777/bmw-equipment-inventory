package com.example.stocktake.web;

import com.example.stocktake.service.InventoryService;
import com.example.stocktake.web.dto.InventoryResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/inventory")
    public InventoryResponse getInventory() {
        return inventoryService.getInventory();
    }
}
