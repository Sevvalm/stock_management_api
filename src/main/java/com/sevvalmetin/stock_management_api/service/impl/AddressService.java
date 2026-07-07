package com.sevvalmetin.stock_management_api.service.impl;

import com.sevvalmetin.stock_management_api.dto.request.AddressCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.AddressUpdateRequest;
import com.sevvalmetin.stock_management_api.dto.response.AddressResponse;
import com.sevvalmetin.stock_management_api.repository.AddressRepository;
import com.sevvalmetin.stock_management_api.repository.UserRepository;
import com.sevvalmetin.stock_management_api.service.IAddressService;
import org.springframework.beans.factory.annotation.Autowired;
import com.sevvalmetin.stock_management_api.entity.Address;
import com.sevvalmetin.stock_management_api.entity.User;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;
import java.util.List;

@Service
public class AddressService implements IAddressService {

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public AddressResponse addAddress(AddressCreateRequest request) {
        try {
            Optional<User> userOptional = userRepository.findById(request.getUserId());
            if (userOptional.isPresent() == false) {
                throw new Exception("User not found with id: " + request.getUserId());
            }
            User user = userOptional.get();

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

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public AddressResponse updateAddress(Long id, AddressUpdateRequest request) {
        try {
            // ID bilgisini doğrudan parametre olan id'den çekiyoruz:
            Optional<Address> addressOptional = addressRepository.findById(id);
            if (addressOptional.isPresent() == false) {
                throw new Exception("Address not found with id: " + id);
            }
            Address address = addressOptional.get();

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

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<AddressResponse> getActiveAddressesByUserId(Long userId) {
        try {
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

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public void deleteAddress(Long addressId) {
        try {
            Optional<Address> addressOptional = addressRepository.findById(addressId);
            if (addressOptional.isPresent() == false) {
                throw new Exception("Address not found with id: " + addressId);
            }
            Address address = addressOptional.get();

            address.setDeletedDatetime(LocalDateTime.now());
            addressRepository.save(address);

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}