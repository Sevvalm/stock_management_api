package com.sevvalmetin.stock_management_api.dto.response;

import lombok.Data;

@Data
public class SystemLookupResponse {
    private Long id;
    private String lookupGroup;
    private String lookupKey;
    private String displayValue;
    private Boolean isActive;
}