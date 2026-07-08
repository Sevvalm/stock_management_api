package com.sevvalmetin.stock_management_api.dto.response;

import lombok.Data;

@Data
public class CategoryResponse {
    private Long id;
    private String categoryName;
    private Long parentCategoryId;
    private String parentCategoryName;
}