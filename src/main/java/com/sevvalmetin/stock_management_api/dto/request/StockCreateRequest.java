package com.sevvalmetin.stock_management_api.dto.request;

import lombok.Data;

@Data
public class StockCreateRequest {
    private Long productId;
    private Integer quantity;
}