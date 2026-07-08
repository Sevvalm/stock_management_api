package com.sevvalmetin.stock_management_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sevvalmetin.stock_management_api.entity.Buying;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BuyingRepository extends JpaRepository<Buying, Long> {

    List<Buying> findByDeletedDatetimeIsNull();
}