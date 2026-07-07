package com.sevvalmetin.stock_management_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Entity
@Table(name = "buyings")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Buying extends BaseEntity {

    @Column(name = "buying_date", nullable = false)
    private LocalDateTime buyingDate;

    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;
}