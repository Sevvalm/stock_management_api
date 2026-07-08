package com.sevvalmetin.stock_management_api.dto.request;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class BuyingCreateRequest {
    private LocalDateTime buyingDate;
    private List<BuyingDetailRequest> details;
}