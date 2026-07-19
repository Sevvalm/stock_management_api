package com.sevvalmetin.stock_management_api.service.impl;

import com.sevvalmetin.stock_management_api.dto.request.SystemLookupCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.SystemLookupUpdateRequest;
import com.sevvalmetin.stock_management_api.exception.ResourceNotFoundException;
import com.sevvalmetin.stock_management_api.repository.SystemLookupRepository;
import com.sevvalmetin.stock_management_api.dto.response.SystemLookupResponse;
import com.sevvalmetin.stock_management_api.exception.BadRequestException;
import com.sevvalmetin.stock_management_api.service.ISystemLookupService;
import com.sevvalmetin.stock_management_api.exception.BaseException;
import com.sevvalmetin.stock_management_api.entity.SystemLookup;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SystemLookupService implements ISystemLookupService {

    @Autowired
    private SystemLookupRepository systemLookupRepository;

    @Override
    @Transactional
    public SystemLookupResponse createLookup(SystemLookupCreateRequest request) {
        try {
            if (systemLookupRepository.findByLookupGroupAndLookupKeyAndDeletedDatetimeIsNullAndIsActiveTrue(
                    request.getLookupGroup().toUpperCase(), request.getLookupKey().toUpperCase()).isPresent()) {
                throw new BadRequestException("Lookup record already exists for group: " + request.getLookupGroup() + " and key: " + request.getLookupKey());
            }

            SystemLookup lookup = new SystemLookup();
            lookup.setLookupGroup(request.getLookupGroup().toUpperCase());
            lookup.setLookupKey(request.getLookupKey().toUpperCase());
            lookup.setDisplayValue(request.getDisplayValue());
            lookup.setIsActive(true);

            SystemLookup savedLookup = systemLookupRepository.save(lookup);

            return mapToResponse(savedLookup);

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public SystemLookupResponse updateLookup(Long id, SystemLookupUpdateRequest request) {
        try {
            SystemLookup lookup = systemLookupRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Lookup record not found with id: " + id));

            List<String> criticalKeys = List.of("CUSTOMER", "ADMIN", "PENDING", "CANCELLED", "COMPLETED");
            if (criticalKeys.contains(lookup.getLookupKey().toUpperCase()) && !request.getIsActive()) {
                throw new BadRequestException("Sistemden '" + lookup.getLookupKey() + "' tanımı pasifleştirilemez.");
            }

            lookup.setDisplayValue(request.getDisplayValue());
            lookup.setIsActive(request.getIsActive());

            SystemLookup updatedLookup = systemLookupRepository.save(lookup);

            return mapToResponse(updatedLookup);

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public SystemLookupResponse getLookupById(Long id) {
        try {
            SystemLookup lookup = systemLookupRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Lookup record not found with id: " + id));

            return mapToResponse(lookup);

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<SystemLookupResponse> getLookupsByGroup(String groupName) {
        try {
            List<SystemLookup> lookups = systemLookupRepository.findByLookupGroupAndDeletedDatetimeIsNullAndIsActiveTrue(groupName.toUpperCase());
            List<SystemLookupResponse> responses = new ArrayList<>();
            for (SystemLookup lookup : lookups) {
                responses.add(mapToResponse(lookup));
            }
            return responses;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<SystemLookupResponse> getAllLookups() {
        try {
            List<SystemLookup> lookups = systemLookupRepository.findAll();
            List<SystemLookupResponse> responses = new ArrayList<>();
            for (SystemLookup lookup : lookups) {
                if (lookup.getDeletedDatetime() == null) {
                    responses.add(mapToResponse(lookup));
                }
            }
            return responses;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteLookup(Long id) {
        try {
            SystemLookup lookup = systemLookupRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Lookup record not found with id: " + id));

            List<String> criticalKeys = List.of("CUSTOMER", "ADMIN", "PENDING", "CANCELLED", "COMPLETED");
            if (criticalKeys.contains(lookup.getLookupKey().toUpperCase())) {
                throw new BadRequestException("Sistemden '" + lookup.getLookupKey() + "' tanımı silinemez.");
            }

            lookup.setDeletedDatetime(LocalDateTime.now());
            lookup.setIsActive(false);
            systemLookupRepository.save(lookup);

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    private SystemLookupResponse mapToResponse(SystemLookup lookup) {
        SystemLookupResponse response = new SystemLookupResponse();
        response.setId(lookup.getId());
        response.setLookupGroup(lookup.getLookupGroup());
        response.setLookupKey(lookup.getLookupKey());
        response.setDisplayValue(lookup.getDisplayValue());
        response.setIsActive(lookup.getIsActive());
        return response;
    }
}