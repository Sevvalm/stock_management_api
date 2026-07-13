package com.sevvalmetin.stock_management_api.dto.request;

import lombok.Data;

@Data
public class SystemLookupCreateRequest {
    private String lookupGroup;
    private String lookupKey;
    private String displayValue;
}