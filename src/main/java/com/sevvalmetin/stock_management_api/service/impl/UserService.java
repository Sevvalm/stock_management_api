package com.sevvalmetin.stock_management_api.service.impl;

import com.sevvalmetin.stock_management_api.dto.request.UserPasswordUpdateRequest;
import com.sevvalmetin.stock_management_api.exception.EmailAlreadyExistsException;
import com.sevvalmetin.stock_management_api.exception.ResourceNotFoundException;
import com.sevvalmetin.stock_management_api.repository.SystemLookupRepository;
import com.sevvalmetin.stock_management_api.dto.request.UserRegisterRequest;
import com.sevvalmetin.stock_management_api.dto.request.UserUpdateRequest;
import com.sevvalmetin.stock_management_api.exception.BadRequestException;
import com.sevvalmetin.stock_management_api.dto.request.UserLoginRequest;
import com.sevvalmetin.stock_management_api.dto.response.LoginResponse;
import com.sevvalmetin.stock_management_api.security.CustomUserDetails;
import com.sevvalmetin.stock_management_api.repository.UserRepository;
import com.sevvalmetin.stock_management_api.repository.RoleRepository;
import com.sevvalmetin.stock_management_api.dto.response.UserResponse;
import com.sevvalmetin.stock_management_api.exception.BaseException;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.sevvalmetin.stock_management_api.service.IUserService;
import com.sevvalmetin.stock_management_api.entity.SystemLookup;
import org.springframework.transaction.annotation.Transactional;
import com.sevvalmetin.stock_management_api.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import com.sevvalmetin.stock_management_api.entity.Role;
import com.sevvalmetin.stock_management_api.entity.User;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class UserService implements IUserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private SystemLookupRepository systemLookupRepository;

    @Value("${app.defaults.role-key:CUSTOMER}")
    private String defaultRoleKey;

    @Override
    @Transactional
    public UserResponse registerUser(UserRegisterRequest request) {
        try {
            if (userRepository.existsByEmailAndDeletedDatetimeIsNull(request.getEmail())) {
                throw new EmailAlreadyExistsException("Email already exists: " + request.getEmail());
            }

            SystemLookup customerLookup = systemLookupRepository.findByLookupGroupAndLookupKeyAndDeletedDatetimeIsNullAndIsActiveTrue(
                            "ROLE_TYPE", defaultRoleKey.toUpperCase())
                    .orElseThrow(() -> new ResourceNotFoundException("Default Customer role lookup not found: " + defaultRoleKey));

            Role customerRole = roleRepository.findByRoleName(customerLookup)
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found with lookup name: " + defaultRoleKey));

            String hashedPassword = passwordEncoder.encode(request.getPassword());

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
            response.setRoleName(savedUser.getRole().getRoleName().getLookupKey());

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
            response.setRoleName(updatedUser.getRole().getRoleName().getLookupKey());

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

            if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
                throw new BadRequestException("Current password does not match");
            }

            String hashedNewPassword = passwordEncoder.encode(request.getNewPassword());
            user.setPassword(hashedNewPassword);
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

            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new BadRequestException("Invalid email or password");
            }

            CustomUserDetails userDetails = new CustomUserDetails(user);
            String token = jwtService.generateToken(userDetails);

            LoginResponse response = new LoginResponse();
            response.setId(user.getId());
            response.setFirstName(user.getFirstName());
            response.setLastName(user.getLastName());
            response.setEmail(user.getEmail());
            response.setRoleName(user.getRole().getRoleName().getLookupKey());
            response.setToken(token);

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

    @Override
    @Transactional
    public UserResponse updateUserRole(Long id, String roleKey) {
        try {
            User user = userRepository.findByIdAndDeletedDatetimeIsNull(id)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

            SystemLookup roleLookup = systemLookupRepository.findByLookupGroupAndLookupKeyAndDeletedDatetimeIsNullAndIsActiveTrue(
                            "ROLE_TYPE", roleKey.toUpperCase())
                    .orElseThrow(() -> new ResourceNotFoundException("Role lookup not found for key: " + roleKey));

            Role newRole = roleRepository.findByRoleName(roleLookup)
                    .orElseThrow(() -> new ResourceNotFoundException("Role record not found in Role table for lookup: " + roleKey));

            user.setRole(newRole);
            User updatedUser = userRepository.save(user);

            UserResponse response = new UserResponse();
            response.setId(updatedUser.getId());
            response.setFirstName(updatedUser.getFirstName());
            response.setLastName(updatedUser.getLastName());
            response.setEmail(updatedUser.getEmail());
            response.setRoleName(updatedUser.getRole().getRoleName().getLookupKey());

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}