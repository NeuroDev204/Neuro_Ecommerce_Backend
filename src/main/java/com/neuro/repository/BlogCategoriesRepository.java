package com.neuro.repository;

import com.neuro.entity.BlogCategories;
import com.neuro.enums.BlogCategoriesStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BlogCategoriesRepository extends JpaRepository<BlogCategories, Integer> {
    boolean existsByBlogCategoryName(String name);

    Optional<BlogCategories> findBySlug(String slug);

    List<BlogCategories> findByBlogCategoryStatus(BlogCategoriesStatus status);
    long countByBlogCategoryStatus(BlogCategoriesStatus status);
}
