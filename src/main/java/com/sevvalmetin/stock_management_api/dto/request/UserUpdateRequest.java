package com.sevvalmetin.stock_management_api.dto.request;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
}