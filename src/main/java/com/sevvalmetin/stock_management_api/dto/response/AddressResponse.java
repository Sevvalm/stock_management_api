package com.sevvalmetin.stock_management_api.dto.response;

import lombok.Data;

@Data
public class AddressResponse {
    private Long id;
    private Long userId;
    private String title;
    private String addressLine;
    private String city;
    private String country;
}