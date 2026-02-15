package com.neuro.controller;

import com.neuro.dto.request.blog.TagRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.blog.TagResponse;
import com.neuro.service.TagService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tags")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TagController {
    TagService tagService;

    @GetMapping
    public ApiResponse<Page<TagResponse>> getAllTags (
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return  ApiResponse.<Page<TagResponse>>builder()
                .result(tagService.getAllTags(page, size))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<TagResponse> getTagId (
            @PathVariable int id
    ) {
        return  ApiResponse.<TagResponse>builder()
                .result(tagService.getTagById(id))
                .build();
    }


    @GetMapping("/slug/{slug}")
    public ApiResponse<TagResponse> getTagSlug (
            @PathVariable String slug
    ) {
        return  ApiResponse.<TagResponse>builder()
                .result(tagService.getTagBySlug(slug))
                .build();
    }

    @PostMapping
    public ApiResponse<TagResponse> addTag (@RequestBody @Valid TagRequest tagRequest) {
        return ApiResponse.<TagResponse>builder()
                .result(tagService.addTag(tagRequest))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<TagResponse> updateTag (@RequestBody @Valid TagRequest tagRequest,
                                               @PathVariable int id
                                               ) {
        return ApiResponse.<TagResponse>builder()
                .result(tagService.updateTag(id,tagRequest))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteTag (@PathVariable int id) {
        return ApiResponse.<String>builder()
                .result(tagService.deleteTag(id))
                .build();
    }


}
