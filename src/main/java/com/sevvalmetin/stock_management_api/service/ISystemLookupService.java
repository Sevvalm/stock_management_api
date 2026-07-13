package com.sevvalmetin.stock_management_api.service;

import com.sevvalmetin.stock_management_api.dto.request.SystemLookupCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.SystemLookupUpdateRequest;
import com.sevvalmetin.stock_management_api.dto.response.SystemLookupResponse;
import java.util.List;

public interface ISystemLookupService {

    SystemLookupResponse createLookup(SystemLookupCreateRequest request);

    SystemLookupResponse updateLookup(Long id, SystemLookupUpdateRequest request);

    SystemLookupResponse getLookupById(Long id);

    List<SystemLookupResponse> getLookupsByGroup(String groupName);

    List<SystemLookupResponse> getAllLookups();

    void deleteLookup(Long id);
}