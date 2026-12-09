package com.example.stocktake.web.dto;

import java.util.List;

public record ApiErrorResponse(String code, String message, List<ItemError> errors) {

    public record ItemError(String itemCode, String message) {
    }
}
