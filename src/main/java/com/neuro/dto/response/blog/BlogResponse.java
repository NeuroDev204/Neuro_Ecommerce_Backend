package com.neuro.dto.response.blog;

import com.neuro.enums.BlogStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BlogResponse {
    String blogId;
    String title;
    String slug;
    String thumbnailUrl;
    String content;
    String blogCategoryName;
    BlogStatus blogStatus;
    String authorName;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
