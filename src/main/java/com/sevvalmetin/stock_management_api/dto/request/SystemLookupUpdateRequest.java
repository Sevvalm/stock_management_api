package com.sevvalmetin.stock_management_api.dto.request;

import lombok.Data;

@Data
public class SystemLookupUpdateRequest {
    private String displayValue;
    private Boolean isActive;
}