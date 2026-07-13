package com.sevvalmetin.stock_management_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Data;

@Data
@Entity
@Table(name = "system_lookups")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class SystemLookup extends BaseEntity {

    @Column(name = "lookup_group", nullable = false)
    private String lookupGroup; //"ROLE_TYPE", "ORDER_STATUS"

    @Column(name = "lookup_key", nullable = false, unique = true)
    private String lookupKey; //"ADMIN", "CUSTOMER", "PENDING", "COMPLETED", "CANCELLED"

    @Column(name = "display_value", nullable = false)
    private String displayValue; // "Admin", "Customer", "Pending"

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}