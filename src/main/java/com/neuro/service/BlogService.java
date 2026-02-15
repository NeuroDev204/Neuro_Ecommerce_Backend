package com.neuro.service;

import com.neuro.dto.request.blog.BlogRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.blog.BlogResponse;
import com.neuro.entity.Blog;
import com.neuro.entity.BlogCategories;
import com.neuro.entity.User;
import com.neuro.exception.AppException;
import com.neuro.exception.BlogErrorCode;
import com.neuro.exception.UserErrorCode;
import com.neuro.mapper.BlogMapper;
import com.neuro.repository.BlogRepository;
import com.neuro.repository.BlogCategoriesRepository;
import com.neuro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BlogService {
    private final BlogRepository blogRepository;
    private final BlogCategoriesRepository blogCategoriesRepository;
    private final UserRepository userRepository;
    private final BlogMapper blogMapper;

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")

    public BlogResponse create(BlogRequest request) {
        User author = userRepository.findById(request.getAuthorId())
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
        BlogCategories category = blogCategoriesRepository.findById(request.getBlogCategoryId())
                .orElseThrow(() -> new AppException(BlogErrorCode.CATEGORY_BLOG_NOT_FOUND));

        Blog blog = Blog.builder()
                .title(request.getTitle())
                .slug(request.getSlug())
                .thumbnailUrl(request.getThumbnailUrl())
                .content(request.getContent())
                .blogCategory(category)
                .blogStatus(request.getBlogStatus())
                .author(author)
                .createdAt(LocalDateTime.now())
                .build();

        return blogMapper.toResponse(blogRepository.save(blog));
    }
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")

    public BlogResponse update(String blogId, BlogRequest request) {
        Blog blog = blogRepository.findById(blogId)
                .orElseThrow(() -> new AppException(BlogErrorCode.BLOG_NOT_FOUND));

        BlogCategories category = blogCategoriesRepository.findById(request.getBlogCategoryId())
                .orElseThrow(() -> new AppException(BlogErrorCode.CATEGORY_BLOG_NOT_FOUND));

        blog.setTitle(request.getTitle());
        blog.setSlug(request.getSlug());
        blog.setThumbnailUrl(request.getThumbnailUrl());
        blog.setContent(request.getContent());
        blog.setBlogCategory(category);
        blog.setBlogStatus(request.getBlogStatus());
        blog.setUpdatedAt(LocalDateTime.now());

        return blogMapper.toResponse(blogRepository.save(blog));
    }
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")

    public void delete(String blogId) {
        Blog blog = blogRepository.findById(blogId)
                .orElseThrow(() -> new AppException(BlogErrorCode.BLOG_NOT_FOUND));
        blogRepository.delete(blog);
    }

    public List<BlogResponse> getAll() {
        return blogRepository.findAll()
                .stream()
                .map(blogMapper::toResponse)
                .toList();
    }

    public List<BlogResponse> searchByTitle(String keyword) {
        return blogRepository.findByTitleContainingIgnoreCase(keyword)
                .stream()
                .map(blogMapper::toResponse)
                .toList();
    }


    public List<BlogResponse> getByCategory(Integer categoryId) {
        return blogRepository.findByBlogCategory_BlogCategoryId(categoryId)
                .stream()
                .map(blogMapper::toResponse)
                .toList();
    }
    public BlogResponse getById(String id) {
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy blog với ID: " + id));
        return blogMapper.toResponse(blog);
    }
    public BlogResponse getBySlug(String slug) {
        Blog blog = blogRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy blog với slug: " + slug));
        return blogMapper.toResponse(blog);
    }


    public List<BlogResponse> getByAuthor(String userId) {
        return blogRepository.findByAuthor_UserId(userId)
                .stream()
                .map(blogMapper::toResponse)
                .toList();
    }


}