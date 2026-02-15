package com.neuro.controller;

import com.neuro.dto.response.ApiResponse;
import com.neuro.entity.BlogCategories;
import com.neuro.service.BlogCategoriesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/blog-categories")
@RequiredArgsConstructor
public class BlogCategoriesController {
    private final BlogCategoriesService blogCategoriesService;

    @PostMapping
    public ApiResponse<BlogCategories> create(@RequestBody BlogCategories request) {
        return ApiResponse.<BlogCategories>builder()
                .status(HttpStatus.CREATED.value())
                .result(blogCategoriesService.create(request))
                .message("Blog category created successfully")
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<BlogCategories> update(@PathVariable Integer id, @RequestBody BlogCategories request) {
        return ApiResponse.<BlogCategories>builder()
                .status(HttpStatus.OK.value())
                .result(blogCategoriesService.update(id, request))
                .message("Blog category updated successfully")
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Integer id) {
        blogCategoriesService.delete(id);
        return ApiResponse.<Void>builder()
                .status(HttpStatus.NO_CONTENT.value())
                .message("Blog category deleted successfully")
                .build();
    }

    @GetMapping
    public ApiResponse<List<BlogCategories>> getAll() {
        return ApiResponse.<List<BlogCategories>>builder()
                .status(HttpStatus.OK.value())
                .result(blogCategoriesService.getAll())
                .build();
    }

    @GetMapping("/active")
    public ApiResponse<List<BlogCategories>> getActiveCategories() {
        return ApiResponse.<List<BlogCategories>>builder()
                .status(HttpStatus.OK.value())
                .result(blogCategoriesService.getActiveCategories())
                .build();
    }
}
