package com.sevvalmetin.stock_management_api.dto.response;

import lombok.Data;

@Data
public class LoginResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String roleName;
    private String token;
}