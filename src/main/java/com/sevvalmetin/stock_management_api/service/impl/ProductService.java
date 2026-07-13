package com.sevvalmetin.stock_management_api.service.impl;

import com.sevvalmetin.stock_management_api.exception.ResourceNotFoundException;
import com.sevvalmetin.stock_management_api.repository.ProductPriceRepository;
import com.sevvalmetin.stock_management_api.dto.request.ProductCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.ProductUpdateRequest;
import com.sevvalmetin.stock_management_api.repository.CategoryRepository;
import com.sevvalmetin.stock_management_api.repository.ProductRepository;
import com.sevvalmetin.stock_management_api.dto.response.ProductResponse;
import com.sevvalmetin.stock_management_api.repository.StockRepository;
import com.sevvalmetin.stock_management_api.exception.BaseException;
import com.sevvalmetin.stock_management_api.service.IProductService;
import org.springframework.transaction.annotation.Transactional;
import com.sevvalmetin.stock_management_api.entity.ProductPrice;
import org.springframework.beans.factory.annotation.Autowired;
import com.sevvalmetin.stock_management_api.entity.Category;
import com.sevvalmetin.stock_management_api.entity.Product;
import com.sevvalmetin.stock_management_api.entity.Stock;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService implements IProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private ProductPriceRepository productPriceRepository;

    @Override
    @Transactional
    public ProductResponse createProduct(ProductCreateRequest request) {
        try {
            Category category = categoryRepository.findByIdAndDeletedDatetimeIsNull(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

            Product product = new Product();
            product.setProductName(request.getProductName());
            product.setCategory(category);

            Product savedProduct = productRepository.save(product);

            Stock stock = new Stock();
            stock.setProduct(savedProduct);
            stock.setQuantity(0);
            stockRepository.save(stock);

            ProductResponse response = new ProductResponse();
            response.setId(savedProduct.getId());
            response.setProductName(savedProduct.getProductName());
            response.setCategoryId(savedProduct.getCategory().getId());
            response.setCategoryName(savedProduct.getCategory().getCategoryName());

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductUpdateRequest request) {
        try {
            Product product = productRepository.findByIdAndDeletedDatetimeIsNull(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

            Category category = categoryRepository.findByIdAndDeletedDatetimeIsNull(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

            product.setProductName(request.getProductName());
            product.setCategory(category);

            Product updatedProduct = productRepository.save(product);

            ProductResponse response = new ProductResponse();
            response.setId(updatedProduct.getId());
            response.setProductName(updatedProduct.getProductName());
            response.setCategoryId(updatedProduct.getCategory().getId());
            response.setCategoryName(updatedProduct.getCategory().getCategoryName());

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public ProductResponse getProductById(Long id) {
        try {
            Product product = productRepository.findByIdAndDeletedDatetimeIsNull(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

            ProductResponse response = new ProductResponse();
            response.setId(product.getId());
            response.setProductName(product.getProductName());
            response.setCategoryId(product.getCategory().getId());
            response.setCategoryName(product.getCategory().getCategoryName());

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        try {
            List<Product> products = productRepository.findByDeletedDatetimeIsNull();
            List<ProductResponse> responseList = new ArrayList<>();

            for (Product product : products) {
                ProductResponse response = new ProductResponse();
                response.setId(product.getId());
                response.setProductName(product.getProductName());
                response.setCategoryId(product.getCategory().getId());
                response.setCategoryName(product.getCategory().getCategoryName());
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
    @Transactional
    public void deleteProduct(Long id) {
        try {
            Product product = productRepository.findByIdAndDeletedDatetimeIsNull(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

            LocalDateTime deletionTime = LocalDateTime.now();

            product.setDeletedDatetime(deletionTime);
            productRepository.save(product);

            stockRepository.findByProductId(product.getId()).ifPresent(stock -> {
                stock.setDeletedDatetime(deletionTime);
                stockRepository.save(stock);
            });

            List<ProductPrice> productPrices = productPriceRepository.findByProductIdAndDeletedDatetimeIsNull(product.getId());
            for (ProductPrice price : productPrices) {
                price.setDeletedDatetime(deletionTime);
                price.setIsActive(false);
                productPriceRepository.save(price);
            }

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}