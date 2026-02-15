package com.neuro.dto.response.blogcategory;
import com.neuro.enums.BlogCategoriesStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BlogCategoryResponse {
    Integer blogCategoryId;
    String blogCategoryName;
    String slug;
    BlogCategoriesStatus blogCategoryStatus;
}