package com.sevvalmetin.stock_management_api.controller;

import com.sevvalmetin.stock_management_api.dto.request.ProductPriceCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.ProductPriceUpdateRequest;
import com.sevvalmetin.stock_management_api.dto.response.ProductPriceResponse;
import com.sevvalmetin.stock_management_api.service.IProductPriceService;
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
@RequestMapping("/api/prices")
public class ProductPriceController {

    @Autowired
    private IProductPriceService productPriceService;

    @PostMapping("/add")
    public ProductPriceResponse createPrice(@RequestBody ProductPriceCreateRequest request) {
        return productPriceService.createPrice(request);
    }

    @PutMapping("/update/{id}")
    public ProductPriceResponse updatePrice(@PathVariable Long id, @RequestBody ProductPriceUpdateRequest request) {
        return productPriceService.updatePrice(id, request);
    }

    @GetMapping("/history/{productId}")
    public List<ProductPriceResponse> getPriceHistoryByProductId(@PathVariable Long productId) {
        return productPriceService.getPriceHistoryByProductId(productId);
    }

    @GetMapping("/active/{productId}")
    public ProductPriceResponse getActivePriceByProductId(@PathVariable Long productId) {
        return productPriceService.getActivePriceByProductId(productId);
    }

    @DeleteMapping("/delete/{id}")
    public String deletePrice(@PathVariable Long id) {
        productPriceService.deletePrice(id);
        return "Price record deleted successfully";
    }
}