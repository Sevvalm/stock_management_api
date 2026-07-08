package com.sevvalmetin.stock_management_api.dto.request;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductPriceUpdateRequest {
    private BigDecimal price;
    private Boolean isActive;
}