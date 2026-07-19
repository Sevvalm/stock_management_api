package com.sevvalmetin.stock_management_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sevvalmetin.stock_management_api.entity.Stock;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findByProductId(Long productId);

    Optional<Stock> findByProductIdAndDeletedDatetimeIsNull(Long productId);

    Optional<Stock> findByIdAndDeletedDatetimeIsNull(Long id);

    List<Stock> findByDeletedDatetimeIsNull();
}