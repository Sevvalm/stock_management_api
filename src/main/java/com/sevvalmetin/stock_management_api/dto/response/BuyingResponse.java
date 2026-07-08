package com.sevvalmetin.stock_management_api.dto.response;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

@Data
public class BuyingResponse {
    private Long id;
    private LocalDateTime buyingDate;
    private BigDecimal totalAmount;
    private List<BuyingDetailResponse> details;
}