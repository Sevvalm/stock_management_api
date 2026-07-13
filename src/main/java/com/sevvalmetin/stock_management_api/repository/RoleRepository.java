package com.sevvalmetin.stock_management_api.repository;

import com.sevvalmetin.stock_management_api.entity.SystemLookup;
import org.springframework.data.jpa.repository.JpaRepository;
import com.sevvalmetin.stock_management_api.entity.Role;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByRoleName(SystemLookup roleName);
}