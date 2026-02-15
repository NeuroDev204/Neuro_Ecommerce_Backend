package com.neuro.dto.request.blogcategory;

import com.neuro.enums.BlogCategoriesStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BlogCategoryRequest {
    String blogCategoryName;
    String slug;
    BlogCategoriesStatus blogCategoryStatus;
}