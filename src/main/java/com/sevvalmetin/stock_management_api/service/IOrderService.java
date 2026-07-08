package com.sevvalmetin.stock_management_api.service;

import com.sevvalmetin.stock_management_api.dto.request.OrderCreateRequest;
import com.sevvalmetin.stock_management_api.dto.response.OrderResponse;
import com.sevvalmetin.stock_management_api.entity.enums.OrderStatus;
import java.util.List;

public interface IOrderService {

    OrderResponse createOrder(OrderCreateRequest request);

    OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus);

    OrderResponse getOrderById(Long id);

    List<OrderResponse> getAllOrders();

    void deleteOrder(Long id);
}