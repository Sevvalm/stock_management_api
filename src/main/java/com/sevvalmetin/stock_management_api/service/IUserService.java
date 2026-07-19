package com.sevvalmetin.stock_management_api.service;

import com.sevvalmetin.stock_management_api.dto.request.UserPasswordUpdateRequest;
import com.sevvalmetin.stock_management_api.dto.request.UserRegisterRequest;
import com.sevvalmetin.stock_management_api.dto.request.UserUpdateRequest;
import com.sevvalmetin.stock_management_api.dto.request.UserLoginRequest;
import com.sevvalmetin.stock_management_api.dto.response.LoginResponse;
import com.sevvalmetin.stock_management_api.dto.response.UserResponse;
import java.util.List;

public interface IUserService {

    UserResponse registerUser(UserRegisterRequest request);

    UserResponse updateUser(Long id, UserUpdateRequest request);

    LoginResponse loginUser(UserLoginRequest request);

    void updatePassword(Long id, UserPasswordUpdateRequest request);

    void deleteUser(Long userId);

    UserResponse updateUserRole(Long id, String roleKey);

    List<UserResponse> getAllUsers();
}