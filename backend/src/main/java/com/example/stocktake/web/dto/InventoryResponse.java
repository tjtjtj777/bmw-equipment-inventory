package com.example.stocktake.web.dto;

import java.util.List;

public record InventoryResponse(String areaName, List<Item> items) {

    public record Item(String itemCode, String itemName, int systemQuantity) {
    }
}
