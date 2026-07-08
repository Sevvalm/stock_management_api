package com.sevvalmetin.stock_management_api.service.impl;

import com.sevvalmetin.stock_management_api.repository.ProductPriceRepository;
import com.sevvalmetin.stock_management_api.repository.OrderDetailRepository;
import com.sevvalmetin.stock_management_api.dto.response.OrderDetailResponse;
import com.sevvalmetin.stock_management_api.dto.request.OrderDetailRequest;
import com.sevvalmetin.stock_management_api.dto.request.OrderCreateRequest;
import com.sevvalmetin.stock_management_api.repository.AddressRepository;
import com.sevvalmetin.stock_management_api.repository.ProductRepository;
import com.sevvalmetin.stock_management_api.repository.StockRepository;
import com.sevvalmetin.stock_management_api.repository.OrderRepository;
import com.sevvalmetin.stock_management_api.dto.response.OrderResponse;
import com.sevvalmetin.stock_management_api.repository.UserRepository;
import com.sevvalmetin.stock_management_api.entity.enums.OrderStatus;
import com.sevvalmetin.stock_management_api.service.IOrderService;
import com.sevvalmetin.stock_management_api.entity.ProductPrice;
import org.springframework.transaction.annotation.Transactional;
import com.sevvalmetin.stock_management_api.entity.OrderDetail;
import org.springframework.beans.factory.annotation.Autowired;
import com.sevvalmetin.stock_management_api.entity.Address;
import com.sevvalmetin.stock_management_api.entity.Product;
import com.sevvalmetin.stock_management_api.entity.Stock;
import com.sevvalmetin.stock_management_api.entity.Order;
import com.sevvalmetin.stock_management_api.entity.User;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;
import java.util.List;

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

    @Override
    @Transactional
    public OrderResponse createOrder(OrderCreateRequest request) {
        try {
            Optional<User> userOptional = userRepository.findByIdAndDeletedDatetimeIsNull(request.getUserId());
            if (userOptional.isPresent() == false) {
                throw new Exception("User not found with id: " + request.getUserId());
            }
            User user = userOptional.get();

            Optional<Address> addressOptional = addressRepository.findByIdAndDeletedDatetimeIsNull(request.getAddressId());
            if (addressOptional.isPresent() == false) {
                throw new Exception("Address not found with id: " + request.getAddressId());
            }
            Address address = addressOptional.get();

            if (address.getUser().getId().equals(user.getId()) == false) {
                throw new Exception("Address does not belong to the user");
            }

            BigDecimal calculatedTotalAmount = BigDecimal.ZERO;

            for (OrderDetailRequest detailReq : request.getDetails()) {
                Optional<ProductPrice> priceOptional = productPriceRepository.findByProductIdAndIsActiveTrueAndDeletedDatetimeIsNull(detailReq.getProductId());
                if (priceOptional.isPresent() == false) {
                    throw new Exception("Active price not found for product id: " + detailReq.getProductId());
                }
                ProductPrice productPrice = priceOptional.get();

                Optional<Stock> stockOptional = stockRepository.findByProductId(detailReq.getProductId());
                if (stockOptional.isPresent() == false) {
                    throw new Exception("Stock record not found for product id: " + detailReq.getProductId());
                }
                Stock stock = stockOptional.get();

                if (stock.getQuantity() < detailReq.getQuantity()) {
                    throw new Exception("Insufficient stock for product: " + productPrice.getProduct().getProductName() + ". Available: " + stock.getQuantity());
                }

                BigDecimal quantityPrice = productPrice.getPrice().multiply(new BigDecimal(detailReq.getQuantity()));
                calculatedTotalAmount = calculatedTotalAmount.add(quantityPrice);
            }

            Order order = new Order();
            order.setUser(user);
            order.setAddress(address);
            order.setOrderDate(LocalDateTime.now());
            order.setTotalAmount(calculatedTotalAmount);
            order.setStatus(OrderStatus.PENDING);
            Order savedOrder = orderRepository.save(order);

            List<OrderDetailResponse> savedDetailsResponse = new ArrayList<>();

            for (OrderDetailRequest detailReq : request.getDetails()) {
                Optional<Product> productOptional = productRepository.findByIdAndDeletedDatetimeIsNull(detailReq.getProductId());
                if (productOptional.isPresent() == false) {
                    throw new Exception("Product not found with id: " + detailReq.getProductId());
                }
                Product product = productOptional.get();

                Optional<ProductPrice> priceOptional = productPriceRepository.findByProductIdAndIsActiveTrueAndDeletedDatetimeIsNull(detailReq.getProductId());
                ProductPrice productPrice = priceOptional.get();

                OrderDetail orderDetail = new OrderDetail();
                orderDetail.setOrder(savedOrder);
                orderDetail.setProduct(product);
                orderDetail.setQuantity(detailReq.getQuantity());
                orderDetail.setUnitPrice(productPrice.getPrice());
                OrderDetail savedDetail = orderDetailRepository.save(orderDetail);

                Optional<Stock> stockOptional = stockRepository.findByProductId(product.getId());
                Stock stock = stockOptional.get();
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
            response.setStatus(savedOrder.getStatus());
            response.setDetails(savedDetailsResponse);

            return response;

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus) {
        try {
            Optional<Order> orderOptional = orderRepository.findById(orderId);
            if (orderOptional.isPresent() == false) {
                throw new Exception("Order not found with id: " + orderId);
            }
            Order order = orderOptional.get();

            if (order.getStatus() != OrderStatus.CANCELLED && newStatus == OrderStatus.CANCELLED) {
                List<OrderDetail> details = orderDetailRepository.findByOrderIdAndDeletedDatetimeIsNull(order.getId());
                for (OrderDetail detail : details) {
                    Optional<Stock> stockOptional = stockRepository.findByProductId(detail.getProduct().getId());
                    if (stockOptional.isPresent()) {
                        Stock stock = stockOptional.get();
                        stock.setQuantity(stock.getQuantity() + detail.getQuantity());
                        stockRepository.save(stock);
                    }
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
            response.setStatus(updatedOrder.getStatus());
            response.setDetails(detailsResponse);

            return response;

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public OrderResponse getOrderById(Long id) {
        try {
            Optional<Order> orderOptional = orderRepository.findById(id);
            if (orderOptional.isPresent() == false) {
                throw new Exception("Order not found with id: " + id);
            }
            Order order = orderOptional.get();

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
            response.setStatus(order.getStatus());
            response.setDetails(detailsResponse);

            return response;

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
                response.setStatus(order.getStatus());
                response.setDetails(detailsResponse);
                responseList.add(response);
            }

            return responseList;

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        try {
            Optional<Order> orderOptional = orderRepository.findById(id);
            if (orderOptional.isPresent() == false) {
                throw new Exception("Order not found with id: " + id);
            }
            Order order = orderOptional.get();

            order.setDeletedDatetime(LocalDateTime.now());
            orderRepository.save(order);

            List<OrderDetail> details = orderDetailRepository.findByOrderIdAndDeletedDatetimeIsNull(order.getId());
            for (OrderDetail detail : details) {
                detail.setDeletedDatetime(LocalDateTime.now());
                orderDetailRepository.save(detail);
            }

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}