package com.sevvalmetin.stock_management_api.service.impl;

import com.sevvalmetin.stock_management_api.exception.ResourceNotFoundException;
import com.sevvalmetin.stock_management_api.repository.BuyingDetailRepository;
import com.sevvalmetin.stock_management_api.dto.response.BuyingDetailResponse;
import com.sevvalmetin.stock_management_api.dto.request.ProductCreateRequest;
import com.sevvalmetin.stock_management_api.dto.request.BuyingDetailRequest;
import com.sevvalmetin.stock_management_api.dto.request.BuyingCreateRequest;
import com.sevvalmetin.stock_management_api.exception.BadRequestException;
import com.sevvalmetin.stock_management_api.dto.response.ProductResponse;
import com.sevvalmetin.stock_management_api.repository.ProductRepository;
import com.sevvalmetin.stock_management_api.dto.response.BuyingResponse;
import com.sevvalmetin.stock_management_api.repository.BuyingRepository;
import com.sevvalmetin.stock_management_api.exception.BaseException;
import com.sevvalmetin.stock_management_api.service.IProductService;
import com.sevvalmetin.stock_management_api.service.IBuyingService;
import com.sevvalmetin.stock_management_api.service.IStockService;
import com.sevvalmetin.stock_management_api.entity.BuyingDetail;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import com.sevvalmetin.stock_management_api.entity.Product;
import com.sevvalmetin.stock_management_api.entity.Buying;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.ArrayList;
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
    private IStockService stockService;

    @Autowired
    private IProductService productService;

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
                Product product;

                if (detailReq.getProductId() == null) {
                    if (detailReq.getProductName() == null || detailReq.getCategoryId() == null) {
                        throw new BadRequestException("For new products, productName and categoryId are required.");
                    }

                    ProductCreateRequest productCreateRequest = new ProductCreateRequest();
                    productCreateRequest.setProductName(detailReq.getProductName());
                    productCreateRequest.setCategoryId(detailReq.getCategoryId());

                    ProductResponse newProductResponse = productService.createProduct(productCreateRequest);

                    product = productRepository.findByIdAndDeletedDatetimeIsNull(newProductResponse.getId()).get();
                } else {
                    product = productRepository.findByIdAndDeletedDatetimeIsNull(detailReq.getProductId())
                            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + detailReq.getProductId()));
                }

                BuyingDetail buyingDetail = new BuyingDetail();
                buyingDetail.setBuying(savedBuying);
                buyingDetail.setProduct(product);
                buyingDetail.setQuantity(detailReq.getQuantity());
                buyingDetail.setUnitBuyingPrice(detailReq.getUnitBuyingPrice());
                BuyingDetail savedDetail = buyingDetailRepository.save(buyingDetail);

                stockService.increaseStock(product.getId(), detailReq.getQuantity());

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

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public BuyingResponse getBuyingById(Long id) {
        try {
            Buying buying = buyingRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Buying invoice not found with id: " + id));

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

        } catch (BaseException e) {
            throw e;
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

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteBuying(Long id) {
        try {
            Buying buying = buyingRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Buying invoice not found with id: " + id));

            LocalDateTime now = LocalDateTime.now();
            buying.setDeletedDatetime(now);
            buyingRepository.save(buying);

            List<BuyingDetail> details = buyingDetailRepository.findByBuyingIdAndDeletedDatetimeIsNull(buying.getId());
            for (BuyingDetail detail : details) {
                stockService.decreaseStock(detail.getProduct().getId(), detail.getQuantity());
                detail.setDeletedDatetime(now);
                buyingDetailRepository.save(detail);
            }

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}