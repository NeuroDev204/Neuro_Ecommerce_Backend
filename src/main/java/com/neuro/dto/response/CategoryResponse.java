package com.neuro.dto.response;

import com.neuro.enums.CategoryStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategoryResponse {
    private Integer categoryId;
    private String categoryName;
    private String slug;
    private CategoryStatus categoryStatus;
    private String description;
}