package com.sevvalmetin.stock_management_api.dto.response;

import lombok.Data;

@Data
public class StockResponse {
    private Long id;
    private Long productId;
    private String productName;
    private String categoryName;
    private Integer quantity;
}