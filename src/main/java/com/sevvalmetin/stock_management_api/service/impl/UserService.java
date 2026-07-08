package com.sevvalmetin.stock_management_api.service.impl;

import com.sevvalmetin.stock_management_api.dto.request.UserPasswordUpdateRequest;
import com.sevvalmetin.stock_management_api.dto.request.UserRegisterRequest;
import com.sevvalmetin.stock_management_api.dto.request.UserUpdateRequest;
import com.sevvalmetin.stock_management_api.dto.request.UserLoginRequest;
import com.sevvalmetin.stock_management_api.dto.response.LoginResponse;
import com.sevvalmetin.stock_management_api.repository.RoleRepository;
import com.sevvalmetin.stock_management_api.repository.UserRepository;
import com.sevvalmetin.stock_management_api.dto.response.UserResponse;
import com.sevvalmetin.stock_management_api.entity.enums.RoleType;
import com.sevvalmetin.stock_management_api.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import com.sevvalmetin.stock_management_api.entity.Role;
import com.sevvalmetin.stock_management_api.entity.User;
import org.springframework.stereotype.Service;
import org.mindrot.jbcrypt.BCrypt;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserService implements IUserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public UserResponse registerUser(UserRegisterRequest request) {
        try {
            boolean emailCheck = userRepository.existsByEmailAndDeletedDatetimeIsNull(request.getEmail());
            if (emailCheck == true) {
                throw new Exception("Email already exists");
            }

            Optional<Role> roleOptional = roleRepository.findByRoleName(RoleType.CUSTOMER);
            if (roleOptional.isPresent() == false) {
                throw new Exception("Role CUSTOMER not found");
            }
            Role customerRole = roleOptional.get();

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

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        try {
            Optional<User> userOptional = userRepository.findByIdAndDeletedDatetimeIsNull(id);
            if (userOptional.isPresent() == false) {
                throw new Exception("User not found with id: " + id);
            }
            User user = userOptional.get();

            if (user.getEmail().equalsIgnoreCase(request.getEmail()) == false) {
                boolean emailCheck = userRepository.existsByEmailAndDeletedDatetimeIsNull(request.getEmail());
                if (emailCheck == true) {
                    throw new Exception("Email already exists");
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

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public void updatePassword(Long id, UserPasswordUpdateRequest request) {
        try {
            Optional<User> userOptional = userRepository.findByIdAndDeletedDatetimeIsNull(id);
            if (userOptional.isPresent() == false) {
                throw new Exception("User not found with id: " + id);
            }
            User user = userOptional.get();

            boolean isOldPasswordMatch = BCrypt.checkpw(request.getOldPassword(), user.getPassword());
            if (isOldPasswordMatch == false) {
                throw new Exception("Current password does not match");
            }

            String hashedNewPassword = BCrypt.hashpw(request.getNewPassword(), BCrypt.gensalt());
            user.setPassword(hashedNewPassword);
            userRepository.save(user);

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public LoginResponse loginUser(UserLoginRequest request) {
        try {
            Optional<User> userOptional = userRepository.findByEmailAndDeletedDatetimeIsNull(request.getEmail());
            if (userOptional.isPresent() == false) {
                throw new Exception("Invalid email or password");
            }
            User user = userOptional.get();

            boolean isPasswordMatch = BCrypt.checkpw(request.getPassword(), user.getPassword());
            if (isPasswordMatch == false) {
                throw new Exception("Invalid email or password");
            }

            LoginResponse response = new LoginResponse();
            response.setId(user.getId());
            response.setFirstName(user.getFirstName());
            response.setLastName(user.getLastName());
            response.setEmail(user.getEmail());
            response.setRoleName(user.getRole().getRoleName().name());

            return response;

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public void deleteUser(Long userId) {
        try {
            Optional<User> userOptional = userRepository.findByIdAndDeletedDatetimeIsNull(userId);
            if (userOptional.isPresent() == false) {
                throw new Exception("User not found with id: " + userId);
            }
            User user = userOptional.get();

            user.setDeletedDatetime(LocalDateTime.now());
            userRepository.save(user);

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}