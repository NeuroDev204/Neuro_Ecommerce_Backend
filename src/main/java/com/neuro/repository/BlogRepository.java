package com.neuro.repository;

import com.neuro.entity.Blog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BlogRepository extends JpaRepository<Blog, String> {
    List<Blog> findByAuthor_UserId(String userId);
    List<Blog> findByTitleContainingIgnoreCase(String keyword);
    List<Blog> findByBlogCategory_BlogCategoryId(Integer categoryId);
    Optional<Blog> findBySlug(String slug);
    @Query("SELECT b.author.name AS authorName, COUNT(b) AS totalBlogs FROM Blog b GROUP BY b.author.name")
    List<Object[]> countBlogsByAuthor();
}