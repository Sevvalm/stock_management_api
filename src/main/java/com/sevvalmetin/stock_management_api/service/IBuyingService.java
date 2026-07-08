package com.sevvalmetin.stock_management_api.service;

import com.sevvalmetin.stock_management_api.dto.request.BuyingCreateRequest;
import com.sevvalmetin.stock_management_api.dto.response.BuyingResponse;
import java.util.List;

public interface IBuyingService {

    BuyingResponse createBuying(BuyingCreateRequest request);

    BuyingResponse getBuyingById(Long id);

    List<BuyingResponse> getAllBuyings();

    void deleteBuying(Long id);
}