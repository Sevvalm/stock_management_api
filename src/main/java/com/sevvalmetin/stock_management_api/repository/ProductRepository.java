package com.sevvalmetin.stock_management_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sevvalmetin.stock_management_api.entity.Product;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByDeletedDatetimeIsNull();

    Optional<Product> findByIdAndDeletedDatetimeIsNull(Long id);
}