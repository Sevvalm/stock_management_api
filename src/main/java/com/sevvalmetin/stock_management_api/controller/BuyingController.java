package com.sevvalmetin.stock_management_api.controller;

import com.sevvalmetin.stock_management_api.dto.request.BuyingCreateRequest;
import com.sevvalmetin.stock_management_api.dto.response.BuyingResponse;
import com.sevvalmetin.stock_management_api.service.IBuyingService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@RestController
@RequestMapping("/api/buyings")
public class BuyingController {

    @Autowired
    private IBuyingService buyingService;

    @PostMapping("/add")
    public BuyingResponse createBuying(@RequestBody BuyingCreateRequest request) {
        return buyingService.createBuying(request);
    }

    @GetMapping("/{id}")
    public BuyingResponse getBuyingById(@PathVariable Long id) {
        return buyingService.getBuyingById(id);
    }

    @GetMapping("/all")
    public List<BuyingResponse> getAllBuyings() {
        return buyingService.getAllBuyings();
    }

    @DeleteMapping("/delete/{id}")
    public String deleteBuying(@PathVariable Long id) {
        buyingService.deleteBuying(id);
        return "Buying invoice deleted successfully";
    }
}