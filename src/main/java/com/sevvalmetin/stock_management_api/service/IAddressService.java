package com.sevvalmetin.stock_management_api.service;

import com.sevvalmetin.stock_management_api.dto.request.AddressCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.AddressUpdateRequest;
import com.sevvalmetin.stock_management_api.dto.response.AddressResponse;
import java.util.List;

public interface IAddressService {

    AddressResponse addAddress(AddressCreateRequest request);

    AddressResponse updateAddress(Long id, AddressUpdateRequest request);

    List<AddressResponse> getActiveAddressesByUserId(Long userId);

    void deleteAddress(Long addressId);
}