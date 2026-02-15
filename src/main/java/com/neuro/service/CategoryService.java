package com.neuro.service;


import com.neuro.dto.request.CategoryRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.CategoryResponse;
import com.neuro.entity.Category;
import com.neuro.enums.CategoryStatus;
import com.neuro.exception.AppException;
import com.neuro.exception.CategoryErrorCode;
import com.neuro.mapper.CategoryMapper;
import com.neuro.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor

public class CategoryService {

    private final CategoryRepository categoryRepo;
    private final CategoryMapper categoryMapper;

    public CategoryResponse creatCategory (CategoryRequest cateRequest)
    {
        if (categoryRepo.existsByCategoryName(cateRequest.getCategoryName()))
        {
            throw  new AppException(CategoryErrorCode.CATEGORY_EXISTS);
        }
        Category category = categoryMapper.toEntity(cateRequest);
        return categoryMapper.toResponse(categoryRepo.save(category));
    }
    public List<CategoryResponse> getAll() {
        return categoryRepo.findByCategoryStatus(CategoryStatus.ACTIVE)
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }
    public CategoryResponse getById (Integer id)
    {
        return categoryMapper.toResponse(categoryRepo.findById(id).orElseThrow(() -> new AppException( CategoryErrorCode.CATEGORY_NOT_FOUND)));
    }
    public CategoryResponse getCategoryByName(String name) {
        Category category = categoryRepo.findByCategoryName(name)
                .orElseThrow(() -> new AppException(CategoryErrorCode.CATEGORY_NOT_FOUND));
        return categoryMapper.toResponse(category);
    }
    public void delete(Integer id) {
        Category category = categoryRepo.findById(id)
                .orElseThrow(() -> new AppException(CategoryErrorCode.CATEGORY_NOT_FOUND));

        // thay vì delete khỏi DB -> đổi status
        category.setCategoryStatus(CategoryStatus.DELETED);
        categoryRepo.save(category);
    }

    public CategoryResponse update ( Integer id,CategoryRequest categoryReq)
    {
        Category category = categoryRepo.findById(id).orElseThrow(()-> new AppException(CategoryErrorCode.CATEGORY_NOT_FOUND));
        categoryMapper.updateCategoryFromRequest(categoryReq , category);
        return categoryMapper.toResponse(categoryRepo.save(category));
    }
}
