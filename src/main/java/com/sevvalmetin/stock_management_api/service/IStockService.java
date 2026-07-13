package com.sevvalmetin.stock_management_api.service;

import com.sevvalmetin.stock_management_api.dto.request.StockCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.StockUpdateRequest;
import com.sevvalmetin.stock_management_api.dto.response.StockResponse;
import java.util.List;

public interface IStockService {

    StockResponse createStock(StockCreateRequest request);

    StockResponse updateStock(Long id, StockUpdateRequest request);

    StockResponse getStockByProductId(Long productId);

    List<StockResponse> getAllStocks();

    void increaseStock(Long productId, Integer quantity);

    void decreaseStock(Long productId, Integer quantity);
}