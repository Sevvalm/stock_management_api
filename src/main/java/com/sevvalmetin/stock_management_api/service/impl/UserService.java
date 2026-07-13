package com.sevvalmetin.stock_management_api.service.impl;

import com.sevvalmetin.stock_management_api.dto.request.UserPasswordUpdateRequest;
import com.sevvalmetin.stock_management_api.exception.EmailAlreadyExistsException;
import com.sevvalmetin.stock_management_api.exception.ResourceNotFoundException;
import com.sevvalmetin.stock_management_api.dto.request.UserRegisterRequest;
import com.sevvalmetin.stock_management_api.exception.BadRequestException;
import com.sevvalmetin.stock_management_api.dto.request.UserUpdateRequest;
import com.sevvalmetin.stock_management_api.dto.request.UserLoginRequest;
import com.sevvalmetin.stock_management_api.dto.response.LoginResponse;
import com.sevvalmetin.stock_management_api.repository.RoleRepository;
import com.sevvalmetin.stock_management_api.repository.UserRepository;
import com.sevvalmetin.stock_management_api.dto.response.UserResponse;
import com.sevvalmetin.stock_management_api.exception.BaseException;
import com.sevvalmetin.stock_management_api.entity.enums.RoleType;
import com.sevvalmetin.stock_management_api.service.IUserService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import com.sevvalmetin.stock_management_api.entity.Role;
import com.sevvalmetin.stock_management_api.entity.User;
import org.springframework.stereotype.Service;
import org.mindrot.jbcrypt.BCrypt;
import java.time.LocalDateTime;

@Service
public class UserService implements IUserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Override
    @Transactional
    public UserResponse registerUser(UserRegisterRequest request) {
        try {
            if (userRepository.existsByEmailAndDeletedDatetimeIsNull(request.getEmail())) {
                throw new EmailAlreadyExistsException("Email already exists: " + request.getEmail());
            }

            Role customerRole = roleRepository.findByRoleName(RoleType.CUSTOMER)
                    .orElseThrow(() -> new ResourceNotFoundException("Role CUSTOMER not found"));

            String hashedPassword = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());

            User user = new User();
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setEmail(request.getEmail());
            user.setPassword(hashedPassword);
            user.setRole(customerRole);

            User savedUser = userRepository.save(user);

            UserResponse response = new UserResponse();
            response.setId(savedUser.getId());
            response.setFirstName(savedUser.getFirstName());
            response.setLastName(savedUser.getLastName());
            response.setEmail(savedUser.getEmail());
            response.setRoleName(savedUser.getRole().getRoleName().name());

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        try {
            User user = userRepository.findByIdAndDeletedDatetimeIsNull(id)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

            if (!user.getEmail().equalsIgnoreCase(request.getEmail())) {
                if (userRepository.existsByEmailAndDeletedDatetimeIsNull(request.getEmail())) {
                    throw new EmailAlreadyExistsException("Email already exists: " + request.getEmail());
                }
            }

            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setEmail(request.getEmail());

            User updatedUser = userRepository.save(user);

            UserResponse response = new UserResponse();
            response.setId(updatedUser.getId());
            response.setFirstName(updatedUser.getFirstName());
            response.setLastName(updatedUser.getLastName());
            response.setEmail(updatedUser.getEmail());
            response.setRoleName(updatedUser.getRole().getRoleName().name());

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public void updatePassword(Long id, UserPasswordUpdateRequest request) {
        try {
            User user = userRepository.findByIdAndDeletedDatetimeIsNull(id)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

            if (!BCrypt.checkpw(request.getOldPassword(), user.getPassword())) {
                throw new BadRequestException("Current password does not match");
            }

            String hashedPassword = BCrypt.hashpw(request.getNewPassword(), BCrypt.gensalt());
            user.setPassword(hashedPassword);
            userRepository.save(user);

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public LoginResponse loginUser(UserLoginRequest request) {
        try {
            User user = userRepository.findByEmailAndDeletedDatetimeIsNull(request.getEmail())
                    .orElseThrow(() -> new BadRequestException("Invalid email or password"));

            if (!BCrypt.checkpw(request.getPassword(), user.getPassword())) {
                throw new BadRequestException("Invalid email or password");
            }

            LoginResponse response = new LoginResponse();
            response.setId(user.getId());
            response.setFirstName(user.getFirstName());
            response.setLastName(user.getLastName());
            response.setEmail(user.getEmail());
            response.setRoleName(user.getRole().getRoleName().name());

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        try {
            User user = userRepository.findByIdAndDeletedDatetimeIsNull(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

            user.setDeletedDatetime(LocalDateTime.now());
            userRepository.save(user);

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}