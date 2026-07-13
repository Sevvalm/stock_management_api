package com.sevvalmetin.stock_management_api.repository;

import com.sevvalmetin.stock_management_api.entity.SystemLookup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface SystemLookupRepository extends JpaRepository<SystemLookup, Long> {

    Optional<SystemLookup> findByLookupGroupAndLookupKeyAndDeletedDatetimeIsNullAndIsActiveTrue(String lookupGroup, String lookupKey);

    List<SystemLookup> findByLookupGroupAndDeletedDatetimeIsNullAndIsActiveTrue(String lookupGroup);
}