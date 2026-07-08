package com.sevvalmetin.stock_management_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sevvalmetin.stock_management_api.entity.Category;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByDeletedDatetimeIsNull();

    Optional<Category> findByIdAndDeletedDatetimeIsNull(Long id);
}