package com.sevvalmetin.stock_management_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sevvalmetin.stock_management_api.entity.Order;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByDeletedDatetimeIsNull();

    List<Order> findByUserIdAndDeletedDatetimeIsNull(Long userId);
}