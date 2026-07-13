package com.sevvalmetin.stock_management_api.dto.request;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class BuyingDetailRequest {
    private Long productId;
    private String productName;
    private Long categoryId;
    private Integer quantity;
    private BigDecimal unitBuyingPrice;
}