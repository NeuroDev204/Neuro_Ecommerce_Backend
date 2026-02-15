package com.neuro.entity;

import com.neuro.enums.BlogCategoriesStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "blog_categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class BlogCategories {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer blogCategoryId;
    @Column(
            name = "blog_category_name",
            nullable = false,
            unique = true,
            columnDefinition = "VARCHAR(255) COLLATE utf8mb4_unicode_ci"
    )
    String blogCategoryName;
    @Column(name = "slug")
    String slug;
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    BlogCategoriesStatus blogCategoryStatus;
}
