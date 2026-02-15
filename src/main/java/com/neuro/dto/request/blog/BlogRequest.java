package com.neuro.dto.request.blog;

import com.neuro.enums.BlogStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BlogRequest {
    String title;
    String slug;
    String thumbnailUrl;
    String content;
    Integer blogCategoryId;
    BlogStatus blogStatus;
    String authorId; // user id của author
}
