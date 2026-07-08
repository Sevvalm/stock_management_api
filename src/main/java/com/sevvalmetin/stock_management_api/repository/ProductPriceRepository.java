package com.sevvalmetin.stock_management_api.repository;

import com.sevvalmetin.stock_management_api.entity.ProductPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface ProductPriceRepository extends JpaRepository<ProductPrice, Long> {

    List<ProductPrice> findByProductIdAndIsActiveTrue(Long productId);

    List<ProductPrice> findByProductIdAndDeletedDatetimeIsNull(Long productId);

    Optional<ProductPrice> findByProductIdAndIsActiveTrueAndDeletedDatetimeIsNull(Long productId);
}