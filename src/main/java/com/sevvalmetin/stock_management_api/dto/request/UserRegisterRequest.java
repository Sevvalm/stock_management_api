package com.sevvalmetin.stock_management_api.dto.request;

import lombok.Data;

@Data
public class UserRegisterRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
}