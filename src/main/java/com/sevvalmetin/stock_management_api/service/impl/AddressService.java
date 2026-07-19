package com.sevvalmetin.stock_management_api.service.impl;

import com.sevvalmetin.stock_management_api.exception.ResourceNotFoundException;
import com.sevvalmetin.stock_management_api.dto.request.AddressCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.AddressUpdateRequest;
import com.sevvalmetin.stock_management_api.exception.BadRequestException;
import com.sevvalmetin.stock_management_api.repository.AddressRepository;
import com.sevvalmetin.stock_management_api.dto.response.AddressResponse;
import com.sevvalmetin.stock_management_api.security.CustomUserDetails;
import com.sevvalmetin.stock_management_api.repository.UserRepository;
import com.sevvalmetin.stock_management_api.exception.BaseException;
import com.sevvalmetin.stock_management_api.service.IAddressService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import com.sevvalmetin.stock_management_api.entity.Address;
import com.sevvalmetin.stock_management_api.entity.User;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AddressService implements IAddressService {

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional
    public AddressResponse addAddress(AddressCreateRequest request) {
        try {
            org.springframework.security.core.Authentication authentication =
                    org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            CustomUserDetails currentUserDetails = (CustomUserDetails) authentication.getPrincipal();
            User currentUser = currentUserDetails.getUser();
            String currentUserRole = currentUser.getRole().getLookupKey();

            if (!currentUserRole.equalsIgnoreCase("ADMIN") && !currentUser.getId().equals(request.getUserId())) {
                throw new BadRequestException("You are not authorized to add address for this user");
            }

            User user = userRepository.findByIdAndDeletedDatetimeIsNull(request.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getUserId()));

            Address address = new Address();
            address.setUser(user);
            address.setTitle(request.getTitle());
            address.setAddressLine(request.getAddressLine());
            address.setCity(request.getCity());

            Address savedAddress = addressRepository.save(address);

            AddressResponse response = new AddressResponse();
            response.setId(savedAddress.getId());
            response.setUserId(savedAddress.getUser().getId());
            response.setTitle(savedAddress.getTitle());
            response.setAddressLine(savedAddress.getAddressLine());
            response.setCity(savedAddress.getCity());
            response.setCountry(savedAddress.getCountry());

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(Long id, AddressUpdateRequest request) {
        try {
            org.springframework.security.core.Authentication authentication =
                    org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            CustomUserDetails currentUserDetails = (CustomUserDetails) authentication.getPrincipal();
            User currentUser = currentUserDetails.getUser();
            String currentUserRole = currentUser.getRole().getLookupKey();

            Address address = addressRepository.findByIdAndDeletedDatetimeIsNull(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + id));

            if (!currentUserRole.equalsIgnoreCase("ADMIN") && !address.getUser().getId().equals(currentUser.getId())) {
                throw new BadRequestException("You are not authorized to update this address");
            }

            address.setTitle(request.getTitle());
            address.setAddressLine(request.getAddressLine());
            address.setCity(request.getCity());

            Address updatedAddress = addressRepository.save(address);

            AddressResponse response = new AddressResponse();
            response.setId(updatedAddress.getId());
            response.setUserId(updatedAddress.getUser().getId());
            response.setTitle(updatedAddress.getTitle());
            response.setAddressLine(updatedAddress.getAddressLine());
            response.setCity(updatedAddress.getCity());
            response.setCountry(updatedAddress.getCountry());

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<AddressResponse> getActiveAddressesByUserId(Long userId) {
        try {
            org.springframework.security.core.Authentication authentication =
                    org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            CustomUserDetails currentUserDetails = (CustomUserDetails) authentication.getPrincipal();
            User currentUser = currentUserDetails.getUser();
            String currentUserRole = currentUser.getRole().getLookupKey();

            if (!currentUserRole.equalsIgnoreCase("ADMIN") && !currentUser.getId().equals(userId)) {
                throw new BadRequestException("You are not authorized to retrieve addresses of this user");
            }

            List<Address> addresses = addressRepository.findByUserIdAndDeletedDatetimeIsNull(userId);
            List<AddressResponse> responseList = new ArrayList<>();

            for (Address address : addresses) {
                AddressResponse response = new AddressResponse();
                response.setId(address.getId());
                response.setUserId(address.getUser().getId());
                response.setTitle(address.getTitle());
                response.setAddressLine(address.getAddressLine());
                response.setCity(address.getCity());
                response.setCountry(address.getCountry());
                responseList.add(response);
            }

            return responseList;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteAddress(Long addressId) {
        try {
            org.springframework.security.core.Authentication authentication =
                    org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            CustomUserDetails currentUserDetails = (CustomUserDetails) authentication.getPrincipal();
            User currentUser = currentUserDetails.getUser();
            String currentUserRole = currentUser.getRole().getLookupKey();

            Address address = addressRepository.findByIdAndDeletedDatetimeIsNull(addressId)
                    .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + addressId));

            if (!currentUserRole.equalsIgnoreCase("ADMIN") && !address.getUser().getId().equals(currentUser.getId())) {
                throw new BadRequestException("You are not authorized to delete this address");
            }

            address.setDeletedDatetime(LocalDateTime.now());
            addressRepository.save(address);

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}