package com.neuro.service;

import com.neuro.entity.BlogCategories;
import com.neuro.enums.BlogCategoriesStatus;
import com.neuro.exception.AppException;
import com.neuro.exception.BlogErrorCode;
import com.neuro.repository.BlogCategoriesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BlogCategoriesService {
    private final BlogCategoriesRepository blogCategoriesRepository;
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")

    public BlogCategories create(BlogCategories category) {
        if (blogCategoriesRepository.existsByBlogCategoryName(category.getBlogCategoryName())) {
            throw new AppException(BlogErrorCode.CATEGORY_IS_EXIST);
        }
        return blogCategoriesRepository.save(category);
    }
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")

    public BlogCategories update(Integer id, BlogCategories request) {
        BlogCategories category = blogCategoriesRepository.findById(id)
                .orElseThrow(() -> new AppException(BlogErrorCode.CATEGORY_BLOG_NOT_FOUND));

        category.setBlogCategoryName(request.getBlogCategoryName());
        category.setSlug(request.getSlug());
        category.setBlogCategoryStatus(request.getBlogCategoryStatus());

        return blogCategoriesRepository.save(category);
    }
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")

    public void delete(Integer id) {
        BlogCategories category = blogCategoriesRepository.findById(id)
                .orElseThrow(() -> new AppException(BlogErrorCode.CATEGORY_BLOG_NOT_FOUND));
        // Xóa mềm (chuyển trạng thái)
        category.setBlogCategoryStatus(BlogCategoriesStatus.INACTIVE);
        blogCategoriesRepository.save(category);
    }

    public List<BlogCategories> getAll() {
        return blogCategoriesRepository.findAll();
    }

    public List<BlogCategories> getActiveCategories() {
        return blogCategoriesRepository.findByBlogCategoryStatus(BlogCategoriesStatus.ACTIVE);
    }
}
