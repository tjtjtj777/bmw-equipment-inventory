package com.example.stocktake.service;

import com.example.stocktake.web.dto.ApiErrorResponse.ItemError;

import java.util.List;

/**
 * 盘点请求校验失败，携带按器具聚合后的错误列表。
 */
public class StocktakeValidationException extends RuntimeException {

    private final List<ItemError> errors;

    public StocktakeValidationException(List<ItemError> errors) {
        super("盘点数据校验失败");
        this.errors = List.copyOf(errors);
    }

    public List<ItemError> getErrors() {
        return errors;
    }
}
