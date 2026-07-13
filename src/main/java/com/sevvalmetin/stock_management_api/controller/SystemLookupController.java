package com.sevvalmetin.stock_management_api.controller;

import com.sevvalmetin.stock_management_api.dto.request.SystemLookupCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.SystemLookupUpdateRequest;
import com.sevvalmetin.stock_management_api.dto.response.SystemLookupResponse;
import com.sevvalmetin.stock_management_api.service.ISystemLookupService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@RestController
@RequestMapping("/lookups")
public class SystemLookupController {

    @Autowired
    private ISystemLookupService lookupService;

    @PostMapping("/add")
    public SystemLookupResponse createLookup(@RequestBody SystemLookupCreateRequest request) {
        return lookupService.createLookup(request);
    }

    @PutMapping("/update/{id}")
    public SystemLookupResponse updateLookup(@PathVariable Long id, @RequestBody SystemLookupUpdateRequest request) {
        return lookupService.updateLookup(id, request);
    }

    @GetMapping("/{id}")
    public SystemLookupResponse getLookupById(@PathVariable Long id) {
        return lookupService.getLookupById(id);
    }

    @GetMapping("/group/{groupName}")
    public List<SystemLookupResponse> getLookupsByGroup(@PathVariable String groupName) {
        return lookupService.getLookupsByGroup(groupName);
    }

    @GetMapping("/all")
    public List<SystemLookupResponse> getAllLookups() {
        return lookupService.getAllLookups();
    }

    @DeleteMapping("/delete/{id}")
    public String deleteLookup(@PathVariable Long id) {
        lookupService.deleteLookup(id);
        return "Lookup record deleted successfully";
    }
}