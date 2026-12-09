package com.example.stocktake.service;

import com.example.stocktake.domain.InventoryItem;
import com.example.stocktake.domain.StocktakeOutcome;
import com.example.stocktake.web.dto.ApiErrorResponse.ItemError;
import com.example.stocktake.web.dto.StocktakeRequest;
import com.example.stocktake.web.dto.StocktakeResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StocktakeService {

    private final InventoryService inventoryService;

    public StocktakeService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @Transactional(readOnly = true)
    public StocktakeResponse submit(StocktakeRequest request) {
        if (request == null || request.items() == null || request.items().isEmpty()) {
            throw new StocktakeValidationException(List.of(new ItemError(null, "盘点数据不能为空")));
        }

        List<InventoryItem> inventory = inventoryService.loadItems();
        Set<String> knownCodes = inventory.stream()
                .map(InventoryItem::getItemCode)
                .collect(Collectors.toSet());

        Map<String, Integer> countedByCode = new LinkedHashMap<>();
        List<ItemError> errors = new ArrayList<>();

        for (StocktakeRequest.Line line : request.items()) {
            if (line == null) {
                errors.add(new ItemError(null, "盘点记录不能为空"));
                continue;
            }
            String itemCode = line.itemCode();
            if (itemCode == null || itemCode.isBlank()) {
                errors.add(new ItemError(null, "器具编号不能为空"));
                continue;
            }
            if (!knownCodes.contains(itemCode)) {
                errors.add(new ItemError(itemCode, "器具编号不存在"));
                continue;
            }
            if (countedByCode.containsKey(itemCode)) {
                errors.add(new ItemError(itemCode, "器具编号重复"));
                continue;
            }
            countedByCode.put(itemCode, line.countedQuantity());
        }

        List<StocktakeResponse.Result> results = new ArrayList<>();
        for (InventoryItem item : inventory) {
            Integer counted = countedByCode.get(item.getItemCode());
            if (counted == null) {
                errors.add(new ItemError(item.getItemCode(), "未填写实盘数量"));
                continue;
            }
            if (counted < 0) {
                errors.add(new ItemError(item.getItemCode(), "实盘数量不能为负数"));
                continue;
            }
            int difference = counted - item.getSystemQuantity();
            StocktakeOutcome outcome = StocktakeOutcome.fromDifference(difference);
            results.add(new StocktakeResponse.Result(
                    item.getItemCode(),
                    item.getItemName(),
                    item.getSystemQuantity(),
                    counted,
                    difference,
                    outcome,
                    outcome.label()));
        }

        if (!errors.isEmpty()) {
            throw new StocktakeValidationException(errors);
        }
        return new StocktakeResponse(InventoryService.areaNameOf(inventory), results);
    }
}
