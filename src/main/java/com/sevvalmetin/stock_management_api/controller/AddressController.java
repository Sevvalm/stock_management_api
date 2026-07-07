package com.sevvalmetin.stock_management_api.controller;

import com.sevvalmetin.stock_management_api.dto.request.AddressCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.AddressUpdateRequest;
import com.sevvalmetin.stock_management_api.dto.response.AddressResponse;
import com.sevvalmetin.stock_management_api.service.IAddressService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    @Autowired
    private IAddressService addressService;

    @PostMapping("/add")
    public AddressResponse addAddress(@RequestBody AddressCreateRequest request) {
        return addressService.addAddress(request);
    }

    @PutMapping("/update/{id}")
    public AddressResponse updateAddress(@PathVariable Long id, @RequestBody AddressUpdateRequest request) {
        return addressService.updateAddress(id, request);
    }

    @GetMapping("/user/{userId}")
    public List<AddressResponse> getActiveAddressesByUserId(@PathVariable Long userId) {
        return addressService.getActiveAddressesByUserId(userId);
    }

    @DeleteMapping("/delete/{addressId}")
    public String deleteAddress(@PathVariable Long addressId) {
        addressService.deleteAddress(addressId);
        return "Address deleted successfully";
    }
}