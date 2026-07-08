package com.sevvalmetin.stock_management_api.service.impl;

import com.sevvalmetin.stock_management_api.dto.request.ProductPriceCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.ProductPriceUpdateRequest;
import com.sevvalmetin.stock_management_api.dto.response.ProductPriceResponse;
import com.sevvalmetin.stock_management_api.repository.ProductPriceRepository;
import com.sevvalmetin.stock_management_api.repository.ProductRepository;
import com.sevvalmetin.stock_management_api.service.IProductPriceService;
import com.sevvalmetin.stock_management_api.entity.ProductPrice;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import com.sevvalmetin.stock_management_api.entity.Product;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;
import java.util.List;

@Service
public class ProductPriceService implements IProductPriceService {

    @Autowired
    private ProductPriceRepository productPriceRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    @Transactional
    public ProductPriceResponse createPrice(ProductPriceCreateRequest request) {
        try {
            Optional<Product> productOptional = productRepository.findByIdAndDeletedDatetimeIsNull(request.getProductId());
            if (productOptional.isPresent() == false) {
                throw new Exception("Product not found with id: " + request.getProductId());
            }
            Product product = productOptional.get();

            List<ProductPrice> activePrices = productPriceRepository.findByProductIdAndIsActiveTrue(request.getProductId());
            for (ProductPrice oldPrice : activePrices) {
                oldPrice.setIsActive(false);
                productPriceRepository.save(oldPrice);
            }

            ProductPrice productPrice = new ProductPrice();
            productPrice.setProduct(product);
            productPrice.setPrice(request.getPrice());
            productPrice.setIsActive(true);

            ProductPrice savedPrice = productPriceRepository.save(productPrice);

            ProductPriceResponse response = new ProductPriceResponse();
            response.setId(savedPrice.getId());
            response.setProductId(savedPrice.getProduct().getId());
            response.setProductName(savedPrice.getProduct().getProductName());
            response.setPrice(savedPrice.getPrice());
            response.setIsActive(savedPrice.getIsActive());

            return response;

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public ProductPriceResponse updatePrice(Long id, ProductPriceUpdateRequest request) {
        try {
            Optional<ProductPrice> priceOptional = productPriceRepository.findById(id);
            if (priceOptional.isPresent() == false) {
                throw new Exception("Price record not found with id: " + id);
            }
            ProductPrice productPrice = priceOptional.get();

            productPrice.setPrice(request.getPrice());
            productPrice.setIsActive(request.getIsActive());

            ProductPrice updatedPrice = productPriceRepository.save(productPrice);

            ProductPriceResponse response = new ProductPriceResponse();
            response.setId(updatedPrice.getId());
            response.setProductId(updatedPrice.getProduct().getId());
            response.setProductName(updatedPrice.getProduct().getProductName());
            response.setPrice(updatedPrice.getPrice());
            response.setIsActive(updatedPrice.getIsActive());

            return response;

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<ProductPriceResponse> getPriceHistoryByProductId(Long productId) {
        try {
            List<ProductPrice> prices = productPriceRepository.findByProductIdAndDeletedDatetimeIsNull(productId);
            List<ProductPriceResponse> responseList = new ArrayList<>();

            for (ProductPrice price : prices) {
                ProductPriceResponse response = new ProductPriceResponse();
                response.setId(price.getId());
                response.setProductId(price.getProduct().getId());
                response.setProductName(price.getProduct().getProductName());
                response.setPrice(price.getPrice());
                response.setIsActive(price.getIsActive());
                responseList.add(response);
            }

            return responseList;

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public ProductPriceResponse getActivePriceByProductId(Long productId) {
        try {
            Optional<ProductPrice> priceOptional = productPriceRepository.findByProductIdAndIsActiveTrueAndDeletedDatetimeIsNull(productId);
            if (priceOptional.isPresent() == false) {
                throw new Exception("Active price not found for product: " + productId);
            }
            ProductPrice price = priceOptional.get();

            ProductPriceResponse response = new ProductPriceResponse();
            response.setId(price.getId());
            response.setProductId(price.getProduct().getId());
            response.setProductName(price.getProduct().getProductName());
            response.setPrice(price.getPrice());
            response.setIsActive(price.getIsActive());

            return response;

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deletePrice(Long id) {
        try {
            Optional<ProductPrice> priceOptional = productPriceRepository.findById(id);
            if (priceOptional.isPresent() == false) {
                throw new Exception("Price record not found with id: " + id);
            }
            ProductPrice productPrice = priceOptional.get();

            productPrice.setDeletedDatetime(LocalDateTime.now());
            productPriceRepository.save(productPrice);

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}