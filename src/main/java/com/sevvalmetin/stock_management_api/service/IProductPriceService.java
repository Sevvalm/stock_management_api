package com.sevvalmetin.stock_management_api.service;

import com.sevvalmetin.stock_management_api.dto.request.ProductPriceCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.ProductPriceUpdateRequest;
import com.sevvalmetin.stock_management_api.dto.response.ProductPriceResponse;
import java.util.List;

public interface IProductPriceService {

    ProductPriceResponse createPrice(ProductPriceCreateRequest request);

    ProductPriceResponse updatePrice(Long id, ProductPriceUpdateRequest request);

    List<ProductPriceResponse> getPriceHistoryByProductId(Long productId);

    ProductPriceResponse getActivePriceByProductId(Long productId);

    void deletePrice(Long id);
}