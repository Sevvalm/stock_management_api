package com.sevvalmetin.stock_management_api.service;

import com.sevvalmetin.stock_management_api.dto.response.CategoryResponse;
import java.util.List;

public interface ICategoryService {

    List<CategoryResponse> getAllCategories();

    CategoryResponse getCategoryById(Long id);
}