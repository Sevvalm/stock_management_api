package com.sevvalmetin.stock_management_api.dto.request;

import java.util.List;
import lombok.Data;

@Data
public class OrderCreateRequest {
    private Long userId;
    private Long addressId;
    private List<OrderDetailRequest> details;
}