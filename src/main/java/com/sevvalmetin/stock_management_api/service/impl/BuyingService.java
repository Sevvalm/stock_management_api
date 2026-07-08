package com.sevvalmetin.stock_management_api.service.impl;

import com.sevvalmetin.stock_management_api.repository.BuyingDetailRepository;
import com.sevvalmetin.stock_management_api.dto.response.BuyingDetailResponse;
import com.sevvalmetin.stock_management_api.dto.request.BuyingCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.BuyingDetailRequest;
import com.sevvalmetin.stock_management_api.repository.ProductRepository;
import com.sevvalmetin.stock_management_api.dto.response.BuyingResponse;
import com.sevvalmetin.stock_management_api.repository.BuyingRepository;
import com.sevvalmetin.stock_management_api.repository.StockRepository;
import com.sevvalmetin.stock_management_api.service.IBuyingService;
import org.springframework.transaction.annotation.Transactional;
import com.sevvalmetin.stock_management_api.entity.BuyingDetail;
import org.springframework.beans.factory.annotation.Autowired;
import com.sevvalmetin.stock_management_api.entity.Product;
import com.sevvalmetin.stock_management_api.entity.Buying;
import com.sevvalmetin.stock_management_api.entity.Stock;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;
import java.util.List;

@Service
public class BuyingService implements IBuyingService {

    @Autowired
    private BuyingRepository buyingRepository;

    @Autowired
    private BuyingDetailRepository buyingDetailRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StockRepository stockRepository;

    @Override
    @Transactional
    public BuyingResponse createBuying(BuyingCreateRequest request) {
        try {
            BigDecimal calculatedTotalAmount = BigDecimal.ZERO;
            for (BuyingDetailRequest detailRequest : request.getDetails()) {
                BigDecimal quantityPrice = detailRequest.getUnitBuyingPrice().multiply(new BigDecimal(detailRequest.getQuantity()));
                calculatedTotalAmount = calculatedTotalAmount.add(quantityPrice);
            }

            Buying buying = new Buying();
            buying.setBuyingDate(request.getBuyingDate());
            buying.setTotalAmount(calculatedTotalAmount);
            Buying savedBuying = buyingRepository.save(buying);

            List<BuyingDetailResponse> savedDetailsResponse = new ArrayList<>();

            for (BuyingDetailRequest detailReq : request.getDetails()) {
                Optional<Product> productOptional = productRepository.findByIdAndDeletedDatetimeIsNull(detailReq.getProductId());
                if (productOptional.isPresent() == false) {
                    throw new Exception("Product not found with id: " + detailReq.getProductId());
                }
                Product product = productOptional.get();

                BuyingDetail buyingDetail = new BuyingDetail();
                buyingDetail.setBuying(savedBuying);
                buyingDetail.setProduct(product);
                buyingDetail.setQuantity(detailReq.getQuantity());
                buyingDetail.setUnitBuyingPrice(detailReq.getUnitBuyingPrice());
                BuyingDetail savedDetail = buyingDetailRepository.save(buyingDetail);

                Optional<Stock> stockOptional = stockRepository.findByProductId(product.getId());
                if (stockOptional.isPresent() == false) {
                    throw new Exception("Stock record not found for product: " + product.getProductName());
                }
                Stock stock = stockOptional.get();
                stock.setQuantity(stock.getQuantity() + detailReq.getQuantity());
                stockRepository.save(stock);

                BuyingDetailResponse detailRes = new BuyingDetailResponse();
                detailRes.setId(savedDetail.getId());
                detailRes.setProductId(product.getId());
                detailRes.setProductName(product.getProductName());
                detailRes.setQuantity(savedDetail.getQuantity());
                detailRes.setUnitBuyingPrice(savedDetail.getUnitBuyingPrice());
                savedDetailsResponse.add(detailRes);
            }

            BuyingResponse response = new BuyingResponse();
            response.setId(savedBuying.getId());
            response.setBuyingDate(savedBuying.getBuyingDate());
            response.setTotalAmount(savedBuying.getTotalAmount());
            response.setDetails(savedDetailsResponse);

            return response;

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public BuyingResponse getBuyingById(Long id) {
        try {
            Optional<Buying> buyingOptional = buyingRepository.findById(id);
            if (buyingOptional.isPresent() == false) {
                throw new Exception("Buying invoice not found with id: " + id);
            }
            Buying buying = buyingOptional.get();

            List<BuyingDetail> details = buyingDetailRepository.findByBuyingIdAndDeletedDatetimeIsNull(buying.getId());
            List<BuyingDetailResponse> detailsResponse = new ArrayList<>();

            for (BuyingDetail detail : details) {
                BuyingDetailResponse detailRes = new BuyingDetailResponse();
                detailRes.setId(detail.getId());
                detailRes.setProductId(detail.getProduct().getId());
                detailRes.setProductName(detail.getProduct().getProductName());
                detailRes.setQuantity(detail.getQuantity());
                detailRes.setUnitBuyingPrice(detail.getUnitBuyingPrice());
                detailsResponse.add(detailRes);
            }

            BuyingResponse response = new BuyingResponse();
            response.setId(buying.getId());
            response.setBuyingDate(buying.getBuyingDate());
            response.setTotalAmount(buying.getTotalAmount());
            response.setDetails(detailsResponse);

            return response;

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<BuyingResponse> getAllBuyings() {
        try {
            List<Buying> buyings = buyingRepository.findByDeletedDatetimeIsNull();
            List<BuyingResponse> responseList = new ArrayList<>();

            for (Buying buying : buyings) {
                List<BuyingDetail> details = buyingDetailRepository.findByBuyingIdAndDeletedDatetimeIsNull(buying.getId());
                List<BuyingDetailResponse> detailsResponse = new ArrayList<>();

                for (BuyingDetail detail : details) {
                    BuyingDetailResponse detailRes = new BuyingDetailResponse();
                    detailRes.setId(detail.getId());
                    detailRes.setProductId(detail.getProduct().getId());
                    detailRes.setProductName(detail.getProduct().getProductName());
                    detailRes.setQuantity(detail.getQuantity());
                    detailRes.setUnitBuyingPrice(detail.getUnitBuyingPrice());
                    detailsResponse.add(detailRes);
                }

                BuyingResponse response = new BuyingResponse();
                response.setId(buying.getId());
                response.setBuyingDate(buying.getBuyingDate());
                response.setTotalAmount(buying.getTotalAmount());
                response.setDetails(detailsResponse);
                responseList.add(response);
            }

            return responseList;

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteBuying(Long id) {
        try {
            Optional<Buying> buyingOptional = buyingRepository.findById(id);
            if (buyingOptional.isPresent() == false) {
                throw new Exception("Buying invoice not found with id: " + id);
            }
            Buying buying = buyingOptional.get();

            buying.setDeletedDatetime(LocalDateTime.now());
            buyingRepository.save(buying);

            List<BuyingDetail> details = buyingDetailRepository.findByBuyingIdAndDeletedDatetimeIsNull(buying.getId());
            for (BuyingDetail detail : details) {
                detail.setDeletedDatetime(LocalDateTime.now());
                buyingDetailRepository.save(detail);
            }

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}