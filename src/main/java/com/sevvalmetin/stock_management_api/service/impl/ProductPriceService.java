package com.sevvalmetin.stock_management_api.service.impl;

import com.sevvalmetin.stock_management_api.dto.request.ProductPriceCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.ProductPriceUpdateRequest;
import com.sevvalmetin.stock_management_api.exception.ResourceNotFoundException;
import com.sevvalmetin.stock_management_api.dto.response.ProductPriceResponse;
import com.sevvalmetin.stock_management_api.repository.ProductPriceRepository;
import com.sevvalmetin.stock_management_api.repository.ProductRepository;
import com.sevvalmetin.stock_management_api.service.IProductPriceService;
import com.sevvalmetin.stock_management_api.exception.BaseException;
import org.springframework.transaction.annotation.Transactional;
import com.sevvalmetin.stock_management_api.entity.ProductPrice;
import org.springframework.beans.factory.annotation.Autowired;
import com.sevvalmetin.stock_management_api.entity.Product;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
            Product product = productRepository.findByIdAndDeletedDatetimeIsNull(request.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

            List<ProductPrice> activePrices = productPriceRepository.findByProductIdAndDeletedDatetimeIsNull(request.getProductId());
            for (ProductPrice oldPrice : activePrices) {
                if (oldPrice.getIsActive()) {
                    oldPrice.setIsActive(false);
                    productPriceRepository.save(oldPrice);
                }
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

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public ProductPriceResponse updatePrice(Long id, ProductPriceUpdateRequest request) {
        try {
            ProductPrice productPrice = productPriceRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Price record not found with id: " + id));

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

        } catch (BaseException e) {
            throw e;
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

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public ProductPriceResponse getActivePriceByProductId(Long productId) {
        try {
            ProductPrice price = productPriceRepository.findByProductIdAndIsActiveTrueAndDeletedDatetimeIsNull(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Active price not found for product: " + productId));

            ProductPriceResponse response = new ProductPriceResponse();
            response.setId(price.getId());
            response.setProductId(price.getProduct().getId());
            response.setProductName(price.getProduct().getProductName());
            response.setPrice(price.getPrice());
            response.setIsActive(price.getIsActive());

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deletePrice(Long id) {
        try {
            ProductPrice productPrice = productPriceRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Price record not found with id: " + id));

            productPrice.setDeletedDatetime(LocalDateTime.now());
            productPriceRepository.save(productPrice);

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}