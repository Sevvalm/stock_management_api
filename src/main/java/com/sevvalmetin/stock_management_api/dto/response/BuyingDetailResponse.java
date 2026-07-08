package com.sevvalmetin.stock_management_api.dto.response;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class BuyingDetailResponse {
    private Long id;
    private Long productId;
    private String productName;
    private Integer quantity;
    private BigDecimal unitBuyingPrice;
}