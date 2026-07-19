package com.sevvalmetin.stock_management_api.service.impl;

import com.sevvalmetin.stock_management_api.dto.request.UserPasswordUpdateRequest;
import com.sevvalmetin.stock_management_api.exception.EmailAlreadyExistsException;
import com.sevvalmetin.stock_management_api.exception.ResourceNotFoundException;
import com.sevvalmetin.stock_management_api.repository.SystemLookupRepository;
import com.sevvalmetin.stock_management_api.dto.request.UserRegisterRequest;
import com.sevvalmetin.stock_management_api.dto.request.UserUpdateRequest;
import com.sevvalmetin.stock_management_api.exception.BadRequestException;
import com.sevvalmetin.stock_management_api.dto.request.UserLoginRequest;
import com.sevvalmetin.stock_management_api.repository.AddressRepository;
import com.sevvalmetin.stock_management_api.dto.response.LoginResponse;
import com.sevvalmetin.stock_management_api.security.CustomUserDetails;
import com.sevvalmetin.stock_management_api.repository.UserRepository;
import com.sevvalmetin.stock_management_api.dto.response.UserResponse;
import com.sevvalmetin.stock_management_api.exception.BaseException;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.sevvalmetin.stock_management_api.service.IUserService;
import com.sevvalmetin.stock_management_api.entity.SystemLookup;
import org.springframework.transaction.annotation.Transactional;
import com.sevvalmetin.stock_management_api.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import com.sevvalmetin.stock_management_api.entity.Address;
import org.springframework.beans.factory.annotation.Value;
import com.sevvalmetin.stock_management_api.entity.User;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class UserService implements IUserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AddressRepository addressRepository;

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

            SystemLookup customerRole = systemLookupRepository.findByLookupGroupAndLookupKeyAndDeletedDatetimeIsNullAndIsActiveTrue(
                            "ROLE_TYPE", defaultRoleKey.toUpperCase())
                    .orElseThrow(() -> new ResourceNotFoundException("Default Customer role lookup not found: " + defaultRoleKey));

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
            response.setRoleName(savedUser.getRole().getLookupKey());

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
            org.springframework.security.core.Authentication authentication =
                    org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            CustomUserDetails currentUserDetails = (CustomUserDetails) authentication.getPrincipal();
            User currentUser = currentUserDetails.getUser();
            String currentUserRole = currentUser.getRole().getLookupKey();

            if (!currentUserRole.equalsIgnoreCase("ADMIN") && !currentUser.getId().equals(id)) {
                throw new BadRequestException("You are not authorized to update this user");
            }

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
            response.setRoleName(updatedUser.getRole().getLookupKey());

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
            org.springframework.security.core.Authentication authentication =
                    org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            CustomUserDetails currentUserDetails = (CustomUserDetails) authentication.getPrincipal();
            User currentUser = currentUserDetails.getUser();
            String currentUserRole = currentUser.getRole().getLookupKey();

            if (!currentUserRole.equalsIgnoreCase("ADMIN") && !currentUser.getId().equals(id)) {
                throw new BadRequestException("You are not authorized to update this password");
            }

            User user = userRepository.findByIdAndDeletedDatetimeIsNull(id)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

            if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
                throw new BadRequestException("Current password does not match");
            }

            String hashedPassword = passwordEncoder.encode(request.getNewPassword());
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
            response.setRoleName(user.getRole().getLookupKey());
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
            org.springframework.security.core.Authentication authentication =
                    org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            CustomUserDetails currentUserDetails = (CustomUserDetails) authentication.getPrincipal();
            User currentUser = currentUserDetails.getUser();
            String currentUserRole = currentUser.getRole().getLookupKey();

            if (!currentUserRole.equalsIgnoreCase("ADMIN") && !currentUser.getId().equals(userId)) {
                throw new BadRequestException("You are not authorized to delete this user");
            }

            User user = userRepository.findByIdAndDeletedDatetimeIsNull(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

            LocalDateTime deletionTime = LocalDateTime.now();
            user.setDeletedDatetime(deletionTime);
            userRepository.save(user);

            List<Address> addresses = addressRepository.findByUserIdAndDeletedDatetimeIsNull(userId);
            for (Address address : addresses) {
                address.setDeletedDatetime(deletionTime);
                addressRepository.save(address);
            }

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

            user.setRole(roleLookup);
            User updatedUser = userRepository.save(user);

            UserResponse response = new UserResponse();
            response.setId(updatedUser.getId());
            response.setFirstName(updatedUser.getFirstName());
            response.setLastName(updatedUser.getLastName());
            response.setEmail(updatedUser.getEmail());
            response.setRoleName(updatedUser.getRole().getLookupKey());

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<UserResponse> getAllUsers() {
        try {
            org.springframework.security.core.Authentication authentication =
                    org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            CustomUserDetails currentUserDetails = (CustomUserDetails) authentication.getPrincipal();
            User currentUser = currentUserDetails.getUser();
            String currentUserRole = currentUser.getRole().getLookupKey();

            if (!currentUserRole.equalsIgnoreCase("ADMIN")) {
                throw new BadRequestException("Only administrators can retrieve the list of all users.");
            }

            List<User> users = userRepository.findByDeletedDatetimeIsNull();
            List<UserResponse> responseList = new ArrayList<>();

            for (User user : users) {
                UserResponse response = new UserResponse();
                response.setId(user.getId());
                response.setFirstName(user.getFirstName());
                response.setLastName(user.getLastName());
                response.setEmail(user.getEmail());
                response.setRoleName(user.getRole().getLookupKey());
                responseList.add(response);
            }

            return responseList;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}