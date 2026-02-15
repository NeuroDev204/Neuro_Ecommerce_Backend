package com.neuro.mapper;

import com.neuro.dto.request.CategoryRequest;
import com.neuro.dto.response.CategoryResponse;
import com.neuro.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    Category toEntity(CategoryRequest request);
    CategoryResponse toResponse(Category category);

    void updateCategoryFromRequest(CategoryRequest request, @MappingTarget Category category);
}
