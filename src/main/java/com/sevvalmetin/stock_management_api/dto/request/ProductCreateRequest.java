package com.sevvalmetin.stock_management_api.dto.request;

import lombok.Data;

@Data
public class ProductCreateRequest {
    private String productName;
    private Long categoryId;
}