package com.neuro.entity;

import com.neuro.enums.BlogCategoriesStatus;
import com.neuro.enums.BlogStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Table(name = "blog")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class Blog {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String blogId;
    @Column(name = "title", nullable = false, columnDefinition = "VARCHAR(255) COLLATE utf8mb4_unicode_ci")
    String title;
    @Column(name = "slug")
    String slug;
    @Column(name = "thumbnail_url")
    String thumbnailUrl;
    @Column(name = "content", columnDefinition = "TEXT")
    String content;
    @OneToOne
    @JoinColumn(name = "blog_category_id", nullable = false)
    BlogCategories blogCategory;
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    BlogStatus blogStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    @JsonBackReference(value = "user-blogs")

    User author;

    @Column(name = "created_at")
    LocalDateTime createdAt;
    @Column(name = "updated_at")
    LocalDateTime updatedAt;
}
