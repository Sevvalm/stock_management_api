package com.sevvalmetin.stock_management_api.controller;

import com.sevvalmetin.stock_management_api.dto.request.StockCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.StockUpdateRequest;
import com.sevvalmetin.stock_management_api.dto.response.StockResponse;
import com.sevvalmetin.stock_management_api.service.IStockService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import java.util.List;

@RestController
@RequestMapping("/api/stocks")
public class StockController {

    @Autowired
    private IStockService stockService;

    @PostMapping("/add")
    public StockResponse createStock(@RequestBody StockCreateRequest request) {
        return stockService.createStock(request);
    }

    @PutMapping("/update/{id}")
    public StockResponse updateStock(@PathVariable Long id, @RequestBody StockUpdateRequest request) {
        return stockService.updateStock(id, request);
    }

    @GetMapping("/product/{productId}")
    public StockResponse getStockByProductId(@PathVariable Long productId) {
        return stockService.getStockByProductId(productId);
    }

    @GetMapping("/all")
    public List<StockResponse> getAllStocks() {
        return stockService.getAllStocks();
    }
}