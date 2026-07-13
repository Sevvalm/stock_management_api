package com.sevvalmetin.stock_management_api.service.impl;

import com.sevvalmetin.stock_management_api.exception.ResourceNotFoundException;
import com.sevvalmetin.stock_management_api.dto.response.CategoryResponse;
import com.sevvalmetin.stock_management_api.repository.CategoryRepository;
import com.sevvalmetin.stock_management_api.service.ICategoryService;
import com.sevvalmetin.stock_management_api.exception.BaseException;
import org.springframework.beans.factory.annotation.Autowired;
import com.sevvalmetin.stock_management_api.entity.Category;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryService implements ICategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public List<CategoryResponse> getAllCategories() {
        try {
            List<Category> categories = categoryRepository.findByDeletedDatetimeIsNull();
            List<CategoryResponse> responseList = new ArrayList<>();

            for (Category category : categories) {
                CategoryResponse response = new CategoryResponse();
                response.setId(category.getId());
                response.setCategoryName(category.getCategoryName());
                if (category.getParentCategory() != null) {
                    response.setParentCategoryId(category.getParentCategory().getId());
                    response.setParentCategoryName(category.getParentCategory().getCategoryName());
                }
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
    public CategoryResponse getCategoryById(Long id) {
        try {
            Category category = categoryRepository.findByIdAndDeletedDatetimeIsNull(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

            CategoryResponse response = new CategoryResponse();
            response.setId(category.getId());
            response.setCategoryName(category.getCategoryName());
            if (category.getParentCategory() != null) {
                response.setParentCategoryId(category.getParentCategory().getId());
                response.setParentCategoryName(category.getParentCategory().getCategoryName());
            }

            return response;

        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}