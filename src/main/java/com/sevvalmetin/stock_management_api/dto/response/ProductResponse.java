package com.sevvalmetin.stock_management_api.dto.response;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ProductResponse {
    private Long id;
    private String productName;
    private Long categoryId;
    private String categoryName;
    private BigDecimal price;
}