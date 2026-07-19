package com.sevvalmetin.stock_management_api.service.impl;

import com.sevvalmetin.stock_management_api.exception.InsufficientStockException;
import com.sevvalmetin.stock_management_api.exception.ResourceNotFoundException;
import com.sevvalmetin.stock_management_api.repository.ProductPriceRepository;
import com.sevvalmetin.stock_management_api.repository.SystemLookupRepository;
import com.sevvalmetin.stock_management_api.repository.OrderDetailRepository;
import com.sevvalmetin.stock_management_api.dto.response.OrderDetailResponse;
import com.sevvalmetin.stock_management_api.dto.request.OrderDetailRequest;
import com.sevvalmetin.stock_management_api.dto.request.OrderCreateRequest;
import com.sevvalmetin.stock_management_api.exception.BadRequestException;
import com.sevvalmetin.stock_management_api.repository.AddressRepository;
import com.sevvalmetin.stock_management_api.repository.ProductRepository;
import com.sevvalmetin.stock_management_api.repository.StockRepository;
import com.sevvalmetin.stock_management_api.repository.OrderRepository;
import com.sevvalmetin.stock_management_api.security.CustomUserDetails;
import com.sevvalmetin.stock_management_api.dto.response.OrderResponse;
import com.sevvalmetin.stock_management_api.repository.UserRepository;
import com.sevvalmetin.stock_management_api.exception.BaseException;
import com.sevvalmetin.stock_management_api.service.IOrderService;
import org.springframework.transaction.annotation.Transactional;
import com.sevvalmetin.stock_management_api.entity.SystemLookup;
import com.sevvalmetin.stock_management_api.entity.ProductPrice;
import com.sevvalmetin.stock_management_api.entity.OrderDetail;
import org.springframework.beans.factory.annotation.Autowired;
import com.sevvalmetin.stock_management_api.entity.Address;
import com.sevvalmetin.stock_management_api.entity.Product;
import org.springframework.beans.factory.annotation.Value;
import com.sevvalmetin.stock_management_api.entity.Stock;
import com.sevvalmetin.stock_management_api.entity.Order;
import com.sevvalmetin.stock_management_api.entity.User;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService implements IOrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductPriceRepository productPriceRepository;

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private SystemLookupRepository systemLookupRepository;

    @Value("${app.defaults.order-status-key:PENDING}")
    private String defaultOrderStatusKey;

    @Override
    @Transactional
    public OrderResponse createOrder(OrderCreateRequest request) {
        try {
            User user = userRepository.findByIdAndDeletedDatetimeIsNull(request.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getUserId()));

            Address address = addressRepository.findByIdAndDeletedDatetimeIsNull(request.getAddressId())
                    .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + request.getAddressId()));

            if (!address.getUser().getId().equals(user.getId())) {
                throw new BadRequestException("Address does not belong to the user");
            }

            Map<Long, Integer> aggregatedQuantities = new HashMap<>();
            for (OrderDetailRequest detailReq : request.getDetails()) {
                aggregatedQuantities.put(detailReq.getProductId(),
                        aggregatedQuantities.getOrDefault(detailReq.getProductId(), 0) + detailReq.getQuantity());
            }

            for (Map.Entry<Long, Integer> entry : aggregatedQuantities.entrySet()) {
                Long productId = entry.getKey();
                Integer totalQuantity = entry.getValue();

                ProductPrice productPrice = productPriceRepository.findByProductIdAndIsActiveTrueAndDeletedDatetimeIsNull(productId)
                        .orElseThrow(() -> new ResourceNotFoundException("Active price not found for product id: " + productId));

                Stock stock = stockRepository.findByProductIdAndDeletedDatetimeIsNull(productId)
                        .orElseThrow(() -> new ResourceNotFoundException("Stock record not found for product id: " + productId));

                if (stock.getQuantity() < totalQuantity) {
                    throw new InsufficientStockException("Insufficient stock for product: " + productPrice.getProduct().getProductName() + ". Available: " + stock.getQuantity());
                }
            }

            BigDecimal calculatedTotalAmount = BigDecimal.ZERO;
            for (OrderDetailRequest detailReq : request.getDetails()) {
                ProductPrice productPrice = productPriceRepository.findByProductIdAndIsActiveTrueAndDeletedDatetimeIsNull(detailReq.getProductId()).get();
                BigDecimal quantityPrice = productPrice.getPrice().multiply(new BigDecimal(detailReq.getQuantity()));
                calculatedTotalAmount = calculatedTotalAmount.add(quantityPrice);
            }

            SystemLookup pendingStatus = systemLookupRepository.findByLookupGroupAndLookupKeyAndDeletedDatetimeIsNullAndIsActiveTrue(
                            "ORDER_STATUS", defaultOrderStatusKey.toUpperCase())
                    .orElseThrow(() -> new ResourceNotFoundException("Default order status lookup not found: " + defaultOrderStatusKey));

            Order order = new Order();
            order.setUser(user);
            order.setAddress(address);
            order.setOrderDate(LocalDateTime.now());
            order.setTotalAmount(calculatedTotalAmount);
            order.setStatus(pendingStatus);
            Order savedOrder = orderRepository.save(order);

            List<OrderDetailResponse> savedDetailsResponse = new ArrayList<>();

            for (OrderDetailRequest detailReq : request.getDetails()) {
                Product product = productRepository.findByIdAndDeletedDatetimeIsNull(detailReq.getProductId()).get();
                ProductPrice productPrice = productPriceRepository.findByProductIdAndIsActiveTrueAndDeletedDatetimeIsNull(detailReq.getProductId()).get();

                OrderDetail orderDetail = new OrderDetail();
                orderDetail.setOrder(savedOrder);
                orderDetail.setProduct(product);
                orderDetail.setQuantity(detailReq.getQuantity());
                orderDetail.setUnitPrice(productPrice.getPrice());
                OrderDetail savedDetail = orderDetailRepository.save(orderDetail);

                Stock stock = stockRepository.findByProductIdAndDeletedDatetimeIsNull(product.getId()).get();
                stock.setQuantity(stock.getQuantity() - detailReq.getQuantity());
                stockRepository.save(stock);

                OrderDetailResponse detailRes = new OrderDetailResponse();
                detailRes.setId(savedDetail.getId());
                detailRes.setProductId(product.getId());
                detailRes.setProductName(product.getProductName());
                detailRes.setQuantity(savedDetail.getQuantity());
                detailRes.setUnitPrice(savedDetail.getUnitPrice());
                savedDetailsResponse.add(detailRes);
            }

            OrderResponse response = new OrderResponse();
            response.setId(savedOrder.getId());
            response.setUserId(user.getId());
            response.setUserEmail(user.getEmail());
            response.setAddressId(address.getId());
            response.setAddressTitle(address.getTitle());
            response.setAddressLine(address.getAddressLine());
            response.setOrderDate(savedOrder.getOrderDate());
            response.setTotalAmount(savedOrder.getTotalAmount());
            response.setStatusKey(savedOrder.getStatus().getLookupKey());
            response.setStatusDisplay(savedOrder.getStatus().getDisplayValue());
            response.setDetails(savedDetailsResponse);

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, String newStatusKey) {
        try {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

            org.springframework.security.core.Authentication authentication =
                    org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            CustomUserDetails currentUserDetails = (CustomUserDetails) authentication.getPrincipal();
            User currentUser = currentUserDetails.getUser();
            String currentUserRole = currentUser.getRole().getLookupKey();

            if (currentUserRole.equalsIgnoreCase("CUSTOMER")) {
                if (!order.getUser().getId().equals(currentUser.getId())) {
                    throw new BadRequestException("You can only update your own orders");
                }
                if (!newStatusKey.equalsIgnoreCase("CANCELLED")) {
                    throw new BadRequestException("Customers can only cancel their orders");
                }
                if (!order.getStatus().getLookupKey().equalsIgnoreCase("PENDING")) {
                    throw new BadRequestException("You can only cancel pending orders");
                }
            }

            SystemLookup newStatus = systemLookupRepository.findByLookupGroupAndLookupKeyAndDeletedDatetimeIsNullAndIsActiveTrue(
                            "ORDER_STATUS", newStatusKey.toUpperCase())
                    .orElseThrow(() -> new ResourceNotFoundException("Order status lookup not found: " + newStatusKey));

            if (order.getStatus().getLookupKey().equalsIgnoreCase("CANCELLED")
                    && !newStatus.getLookupKey().equalsIgnoreCase("CANCELLED")) {

                List<OrderDetail> details = orderDetailRepository.findByOrderIdAndDeletedDatetimeIsNull(order.getId());

                for (OrderDetail detail : details) {
                    Stock stock = stockRepository.findByProductIdAndDeletedDatetimeIsNull(detail.getProduct().getId())
                            .orElseThrow(() -> new ResourceNotFoundException("Stock record not found for product id: " + detail.getProduct().getId()));

                    if (stock.getQuantity() < detail.getQuantity()) {
                        throw new InsufficientStockException("Insufficient stock to restore order status. Product: " + detail.getProduct().getProductName() + ". Available: " + stock.getQuantity());
                    }
                }

                for (OrderDetail detail : details) {
                    Stock stock = stockRepository.findByProductIdAndDeletedDatetimeIsNull(detail.getProduct().getId()).get();
                    stock.setQuantity(stock.getQuantity() - detail.getQuantity());
                    stockRepository.save(stock);
                }
            }

            if (!order.getStatus().getLookupKey().equalsIgnoreCase("CANCELLED")
                    && newStatus.getLookupKey().equalsIgnoreCase("CANCELLED")) {

                List<OrderDetail> details = orderDetailRepository.findByOrderIdAndDeletedDatetimeIsNull(order.getId());
                for (OrderDetail detail : details) {
                    stockRepository.findByProductIdAndDeletedDatetimeIsNull(detail.getProduct().getId()).ifPresent(stock -> {
                        stock.setQuantity(stock.getQuantity() + detail.getQuantity());
                        stockRepository.save(stock);
                    });
                }
            }

            order.setStatus(newStatus);
            Order updatedOrder = orderRepository.save(order);

            List<OrderDetail> details = orderDetailRepository.findByOrderIdAndDeletedDatetimeIsNull(updatedOrder.getId());
            List<OrderDetailResponse> detailsResponse = new ArrayList<>();

            for (OrderDetail detail : details) {
                OrderDetailResponse detailRes = new OrderDetailResponse();
                detailRes.setId(detail.getId());
                detailRes.setProductId(detail.getProduct().getId());
                detailRes.setProductName(detail.getProduct().getProductName());
                detailRes.setQuantity(detail.getQuantity());
                detailRes.setUnitPrice(detail.getUnitPrice());
                detailsResponse.add(detailRes);
            }

            OrderResponse response = new OrderResponse();
            response.setId(updatedOrder.getId());
            response.setUserId(updatedOrder.getUser().getId());
            response.setUserEmail(updatedOrder.getUser().getEmail());
            response.setAddressId(updatedOrder.getAddress().getId());
            response.setAddressTitle(updatedOrder.getAddress().getTitle());
            response.setAddressLine(updatedOrder.getAddress().getAddressLine());
            response.setOrderDate(updatedOrder.getOrderDate());
            response.setTotalAmount(updatedOrder.getTotalAmount());
            response.setStatusKey(updatedOrder.getStatus().getLookupKey());
            response.setStatusDisplay(updatedOrder.getStatus().getDisplayValue());
            response.setDetails(detailsResponse);

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public OrderResponse getOrderById(Long id) {
        try {
            Order order = orderRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

            List<OrderDetail> details = orderDetailRepository.findByOrderIdAndDeletedDatetimeIsNull(order.getId());
            List<OrderDetailResponse> detailsResponse = new ArrayList<>();

            for (OrderDetail detail : details) {
                OrderDetailResponse detailRes = new OrderDetailResponse();
                detailRes.setId(detail.getId());
                detailRes.setProductId(detail.getProduct().getId());
                detailRes.setProductName(detail.getProduct().getProductName());
                detailRes.setQuantity(detail.getQuantity());
                detailRes.setUnitPrice(detail.getUnitPrice());
                detailsResponse.add(detailRes);
            }

            OrderResponse response = new OrderResponse();
            response.setId(order.getId());
            response.setUserId(order.getUser().getId());
            response.setUserEmail(order.getUser().getEmail());
            response.setAddressId(order.getAddress().getId());
            response.setAddressTitle(order.getAddress().getTitle());
            response.setAddressLine(order.getAddress().getAddressLine());
            response.setOrderDate(order.getOrderDate());
            response.setTotalAmount(order.getTotalAmount());
            response.setStatusKey(order.getStatus().getLookupKey());
            response.setStatusDisplay(order.getStatus().getDisplayValue());
            response.setDetails(detailsResponse);

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<OrderResponse> getAllOrders() {
        try {
            List<Order> orders = orderRepository.findByDeletedDatetimeIsNull();
            List<OrderResponse> responseList = new ArrayList<>();

            for (Order order : orders) {
                List<OrderDetail> details = orderDetailRepository.findByOrderIdAndDeletedDatetimeIsNull(order.getId());
                List<OrderDetailResponse> detailsResponse = new ArrayList<>();

                for (OrderDetail detail : details) {
                    OrderDetailResponse detailRes = new OrderDetailResponse();
                    detailRes.setId(detail.getId());
                    detailRes.setProductId(detail.getProduct().getId());
                    detailRes.setProductName(detail.getProduct().getProductName());
                    detailRes.setQuantity(detail.getQuantity());
                    detailRes.setUnitPrice(detail.getUnitPrice());
                    detailsResponse.add(detailRes);
                }

                OrderResponse response = new OrderResponse();
                response.setId(order.getId());
                response.setUserId(order.getUser().getId());
                response.setUserEmail(order.getUser().getEmail());
                response.setAddressId(order.getAddress().getId());
                response.setAddressTitle(order.getAddress().getTitle());
                response.setAddressLine(order.getAddress().getAddressLine());
                response.setOrderDate(order.getOrderDate());
                response.setTotalAmount(order.getTotalAmount());
                response.setStatusKey(order.getStatus().getLookupKey());
                response.setStatusDisplay(order.getStatus().getDisplayValue());
                response.setDetails(detailsResponse);
                responseList.add(response);
            }

            return responseList;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        try {
            Order order = orderRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

            LocalDateTime now = LocalDateTime.now();
            order.setDeletedDatetime(now);
            orderRepository.save(order);

            List<OrderDetail> details = orderDetailRepository.findByOrderIdAndDeletedDatetimeIsNull(order.getId());
            for (OrderDetail detail : details) {
                detail.setDeletedDatetime(now);
                orderDetailRepository.save(detail);
            }

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<OrderResponse> getOrdersByUserId(Long userId) {
        try {
            org.springframework.security.core.Authentication authentication =
                    org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            CustomUserDetails currentUserDetails = (CustomUserDetails) authentication.getPrincipal();
            User currentUser = currentUserDetails.getUser();

            String currentUserRole = currentUser.getRole().getLookupKey();

            if (currentUserRole.equalsIgnoreCase("CUSTOMER")) {
                if (!userId.equals(currentUser.getId())) {
                    throw new BadRequestException("You can only retrieve your own orders");
                }
            }

            List<Order> orders = orderRepository.findByUserIdAndDeletedDatetimeIsNull(userId);
            List<OrderResponse> responseList = new ArrayList<>();

            for (Order order : orders) {
                List<OrderDetail> details = orderDetailRepository.findByOrderIdAndDeletedDatetimeIsNull(order.getId());
                List<OrderDetailResponse> detailsResponse = new ArrayList<>();

                for (OrderDetail detail : details) {
                    OrderDetailResponse detailRes = new OrderDetailResponse();
                    detailRes.setId(detail.getId());
                    detailRes.setProductId(detail.getProduct().getId());
                    detailRes.setProductName(detail.getProduct().getProductName());
                    detailRes.setQuantity(detail.getQuantity());
                    detailRes.setUnitPrice(detail.getUnitPrice());
                    detailsResponse.add(detailRes);
                }

                OrderResponse response = new OrderResponse();
                response.setId(order.getId());
                response.setUserId(order.getUser().getId());
                response.setUserEmail(order.getUser().getEmail());
                response.setAddressId(order.getAddress().getId());
                response.setAddressTitle(order.getAddress().getTitle());
                response.setAddressLine(order.getAddress().getAddressLine());
                response.setOrderDate(order.getOrderDate());
                response.setTotalAmount(order.getTotalAmount());
                response.setStatusKey(order.getStatus().getLookupKey());
                response.setStatusDisplay(order.getStatus().getDisplayValue());
                response.setDetails(detailsResponse);
                responseList.add(response);
            }

            return responseList;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}