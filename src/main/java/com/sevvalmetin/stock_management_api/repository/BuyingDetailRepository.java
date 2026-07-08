package com.sevvalmetin.stock_management_api.repository;

import com.sevvalmetin.stock_management_api.entity.BuyingDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BuyingDetailRepository extends JpaRepository<BuyingDetail, Long> {

    List<BuyingDetail> findByBuyingIdAndDeletedDatetimeIsNull(Long buyingId);
}