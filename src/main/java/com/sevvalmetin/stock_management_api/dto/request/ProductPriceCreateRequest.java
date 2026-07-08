package com.sevvalmetin.stock_management_api.dto.request;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductPriceCreateRequest {
    private Long productId;
    private BigDecimal price;
}