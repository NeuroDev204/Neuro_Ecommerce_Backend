package com.neuro.controller;
import com.neuro.dto.request.blog.BlogRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.blog.BlogResponse;
import com.neuro.entity.Blog;
import com.neuro.entity.BlogCategories;
import com.neuro.service.BlogCategoriesService;
import com.neuro.service.BlogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/blogs")
@RequiredArgsConstructor
public class BlogController {
    private final BlogService blogService;

    @PostMapping
    public ApiResponse<BlogResponse> create(@RequestBody BlogRequest request) {
        return ApiResponse.<BlogResponse>builder()
                .result(blogService.create(request))
                .message("Blog created successfully")
                .build();
    }

    @PutMapping("/{blogId}")
    public ApiResponse<BlogResponse> update(@PathVariable String blogId, @RequestBody BlogRequest request) {
        return ApiResponse.<BlogResponse>builder()
                .result(blogService.update(blogId, request))
                .message("Blog updated successfully")
                .build();
    }

    @DeleteMapping("/{blogId}")
    public ApiResponse<Void> delete(@PathVariable String blogId) {
        blogService.delete(blogId);
        return ApiResponse.<Void>builder()
                .message("Blog deleted successfully")
                .build();
    }

    @GetMapping
    public ApiResponse<List<BlogResponse>> getAll() {
        return ApiResponse.<List<BlogResponse>>builder()
                .result(blogService.getAll())
                .build();
    }

    @GetMapping("/search")
    public ApiResponse<List<BlogResponse>> search(@RequestParam String keyword) {
        return ApiResponse.<List<BlogResponse>>builder()
                .result(blogService.searchByTitle(keyword))
                .build();
    }

    @GetMapping("/category/{categoryId}")
    public ApiResponse<List<BlogResponse>> getByCategory(@PathVariable Integer categoryId) {
        return ApiResponse.<List<BlogResponse>>builder()
                .result(blogService.getByCategory(categoryId))
                .build();
    }
    @GetMapping("/{id}")
    public ApiResponse<BlogResponse> getById(@PathVariable String id) {
        return ApiResponse.<BlogResponse>builder()
                .result(blogService.getById(id))
                .build();
    }

    @GetMapping("/author/{userId}")
    public ApiResponse<List<BlogResponse>> getByAuthor(@PathVariable String userId) {
        return ApiResponse.<List<BlogResponse>>builder()
                .result(blogService.getByAuthor(userId))
                .build();
    }
    @GetMapping("/slug/{slug}")
    public ApiResponse<BlogResponse> getBySlug(@PathVariable String slug) {
        return ApiResponse.<BlogResponse>builder()
                .result(blogService.getBySlug(slug))
                .build();
    }


}

