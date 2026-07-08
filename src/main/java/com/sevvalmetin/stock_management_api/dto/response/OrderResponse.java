package com.sevvalmetin.stock_management_api.dto.response;

import com.sevvalmetin.stock_management_api.entity.enums.OrderStatus;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

@Data
public class OrderResponse {
    private Long id;
    private Long userId;
    private String userEmail;
    private Long addressId;
    private String addressTitle;
    private String addressLine;
    private LocalDateTime orderDate;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private List<OrderDetailResponse> details;
}