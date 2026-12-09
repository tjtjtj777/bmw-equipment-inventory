package com.example.stocktake.web.dto;

import com.example.stocktake.domain.StocktakeOutcome;

import java.util.List;

public record StocktakeResponse(String areaName, List<Result> results) {

    public record Result(
            String itemCode,
            String itemName,
            int systemQuantity,
            int countedQuantity,
            int difference,
            StocktakeOutcome result,
            String resultLabel) {
    }
}
