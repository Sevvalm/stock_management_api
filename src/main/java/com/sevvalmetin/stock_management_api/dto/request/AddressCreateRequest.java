package com.sevvalmetin.stock_management_api.dto.request;

import lombok.Data;

@Data
public class AddressCreateRequest {
    private Long userId;
    private String title;
    private String addressLine;
    private String city;
}