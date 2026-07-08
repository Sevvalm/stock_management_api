package com.sevvalmetin.stock_management_api.repository;

import com.sevvalmetin.stock_management_api.entity.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {

    List<OrderDetail> findByOrderIdAndDeletedDatetimeIsNull(Long orderId);
}