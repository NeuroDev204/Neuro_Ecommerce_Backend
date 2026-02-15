package com.neuro.controller;


import com.neuro.dto.request.CategoryRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.CategoryResponse;
import com.neuro.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @PostMapping
    public ApiResponse<CategoryResponse> create(@RequestBody CategoryRequest request) {
        return ApiResponse.<CategoryResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("Category created successfully")
                .result(categoryService.creatCategory(request))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<CategoryResponse> update(@PathVariable Integer id, @RequestBody CategoryRequest request) {
        return ApiResponse.<CategoryResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Category updated successfully")
                .result(categoryService.update(id, request))
                .build();
    }
    @GetMapping("/search")
    public ApiResponse<CategoryResponse> getCategoryByName(@RequestParam String name) {
        return ApiResponse.<CategoryResponse>builder()
                .status(HttpStatus.OK.value())
                .result(categoryService.getCategoryByName(name))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Integer id) {
        categoryService.delete(id);
        return ApiResponse.<Void>builder()
                .status(HttpStatus.NO_CONTENT.value())
                .message("Category deleted successfully")
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<CategoryResponse> getById(@PathVariable Integer id) {
        return ApiResponse.<CategoryResponse>builder()
                .status(HttpStatus.OK.value())
                .result(categoryService.getById(id))
                .build();
    }

    @GetMapping
    public ApiResponse<List<CategoryResponse>> getAll() {
        return ApiResponse.<List<CategoryResponse>>builder()
                .status(HttpStatus.OK.value())
                .result(categoryService.getAll())
                .build();
    }

    @GetMapping("/test")
    public String test() {
      return "success";
    }

}
