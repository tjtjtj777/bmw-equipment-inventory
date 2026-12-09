package com.example.stocktake.web;

import com.example.stocktake.service.StocktakeService;
import com.example.stocktake.web.dto.StocktakeRequest;
import com.example.stocktake.web.dto.StocktakeResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class StocktakeController {

    private final StocktakeService stocktakeService;

    public StocktakeController(StocktakeService stocktakeService) {
        this.stocktakeService = stocktakeService;
    }

    @PostMapping("/stocktake")
    public StocktakeResponse submitStocktake(@RequestBody(required = false) StocktakeRequest request) {
        return stocktakeService.submit(request);
    }
}
