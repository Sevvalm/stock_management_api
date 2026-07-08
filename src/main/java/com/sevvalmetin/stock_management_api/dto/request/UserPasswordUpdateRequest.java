package com.sevvalmetin.stock_management_api.dto.request;

import lombok.Data;

@Data
public class UserPasswordUpdateRequest {
    private String oldPassword;
    private String newPassword;
}