package com.sevvalmetin.stock_management_api.service.impl;

import com.sevvalmetin.stock_management_api.exception.ResourceNotFoundException;
import com.sevvalmetin.stock_management_api.dto.request.StockCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.StockUpdateRequest;
import com.sevvalmetin.stock_management_api.exception.BadRequestException;
import com.sevvalmetin.stock_management_api.repository.ProductRepository;
import com.sevvalmetin.stock_management_api.dto.response.StockResponse;
import com.sevvalmetin.stock_management_api.repository.StockRepository;
import com.sevvalmetin.stock_management_api.exception.BaseException;
import com.sevvalmetin.stock_management_api.service.IStockService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import com.sevvalmetin.stock_management_api.entity.Product;
import com.sevvalmetin.stock_management_api.entity.Stock;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class StockService implements IStockService {

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    @Transactional
    public StockResponse createStock(StockCreateRequest request) {
        try {
            Product product = productRepository.findByIdAndDeletedDatetimeIsNull(request.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

            if (stockRepository.findByProductIdAndDeletedDatetimeIsNull(request.getProductId()).isPresent()) {
                throw new BadRequestException("Stock record already exists for product id: " + request.getProductId());
            }

            Stock stock = new Stock();
            stock.setProduct(product);
            stock.setQuantity(request.getQuantity());

            Stock savedStock = stockRepository.save(stock);

            StockResponse response = new StockResponse();
            response.setId(savedStock.getId());
            response.setProductId(savedStock.getProduct().getId());
            response.setProductName(savedStock.getProduct().getProductName());
            response.setCategoryName(savedStock.getProduct().getCategory().getCategoryName());
            response.setQuantity(savedStock.getQuantity());

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public StockResponse updateStock(Long id, StockUpdateRequest request) {
        try {
            Stock stock = stockRepository.findByIdAndDeletedDatetimeIsNull(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Stock record not found with id: " + id));

            stock.setQuantity(request.getQuantity());

            Stock updatedStock = stockRepository.save(stock);

            StockResponse response = new StockResponse();
            response.setId(updatedStock.getId());
            response.setProductId(updatedStock.getProduct().getId());
            response.setProductName(updatedStock.getProduct().getProductName());
            response.setCategoryName(updatedStock.getProduct().getCategory().getCategoryName());
            response.setQuantity(updatedStock.getQuantity());

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public StockResponse getStockByProductId(Long productId) {
        try {
            Stock stock = stockRepository.findByProductIdAndDeletedDatetimeIsNull(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Stock record not found for product: " + productId));

            StockResponse stockResponse = new StockResponse();
            stockResponse.setId(stock.getId());
            stockResponse.setProductId(stock.getProduct().getId());
            stockResponse.setProductName(stock.getProduct().getProductName());
            stockResponse.setCategoryName(stock.getProduct().getCategory().getCategoryName());
            stockResponse.setQuantity(stock.getQuantity());

            return stockResponse;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<StockResponse> getAllStocks() {
        try {
            List<Stock> stocks = stockRepository.findByDeletedDatetimeIsNull();
            List<StockResponse> responseList = new ArrayList<>();

            for (Stock stock : stocks) {
                StockResponse response = new StockResponse();
                response.setId(stock.getId());
                response.setProductId(stock.getProduct().getId());
                response.setProductName(stock.getProduct().getProductName());
                response.setCategoryName(stock.getProduct().getCategory().getCategoryName());
                response.setQuantity(stock.getQuantity());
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
    public void increaseStock(Long productId, Integer quantity) {
        try {
            Stock stock = stockRepository.findByProductIdAndDeletedDatetimeIsNull(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Stock record not found for product id: " + productId));

            stock.setQuantity(stock.getQuantity() + quantity);
            stockRepository.save(stock);

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public void decreaseStock(Long productId, Integer quantity) {
        try {
            Stock stock = stockRepository.findByProductIdAndDeletedDatetimeIsNull(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Stock record not found for product id: " + productId));

            if (stock.getQuantity() < quantity) {
                throw new BadRequestException("Insufficient stock level for product: " + stock.getProduct().getProductName() + ". Current: " + stock.getQuantity());
            }

            stock.setQuantity(stock.getQuantity() - quantity);
            stockRepository.save(stock);

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}