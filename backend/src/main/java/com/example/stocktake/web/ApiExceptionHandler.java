package com.example.stocktake.web;

import com.example.stocktake.service.StocktakeValidationException;
import com.example.stocktake.web.dto.ApiErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(StocktakeValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleValidationError(StocktakeValidationException ex) {
        return new ApiErrorResponse("VALIDATION_ERROR", ex.getMessage(), ex.getErrors());
    }

    /**
     * 覆盖 JSON 无法解析的情况：1.5 等非整数（已关闭小数截断）、"abc" 等非数字、请求体不是合法 JSON。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleUnreadableBody(HttpMessageNotReadableException ex) {
        return new ApiErrorResponse(
                "INVALID_FORMAT",
                "请求数据格式错误：实盘数量必须为大于等于 0 的整数",
                List.of());
    }
}
