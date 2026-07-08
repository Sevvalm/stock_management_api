package com.sevvalmetin.stock_management_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sevvalmetin.stock_management_api.entity.Category;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

}