package com.sevvalmetin.stock_management_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sevvalmetin.stock_management_api.entity.User;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmailAndDeletedDatetimeIsNull(String email);

    Optional<User> findByEmailAndDeletedDatetimeIsNull(String email);

    Optional<User> findByIdAndDeletedDatetimeIsNull(Long id);

    List<User> findByDeletedDatetimeIsNull();
}