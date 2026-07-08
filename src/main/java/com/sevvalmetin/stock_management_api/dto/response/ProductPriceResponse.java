package com.sevvalmetin.stock_management_api.dto.response;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ProductPriceResponse {
    private Long id;
    private Long productId;
    private String productName;
    private BigDecimal price;
    private Boolean isActive;
}