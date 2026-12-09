package com.example.stocktake.web.dto;

import java.util.List;

public record StocktakeRequest(List<Line> items) {

    public record Line(String itemCode, Integer countedQuantity) {
    }
}
