package com.neuro.dto.response;

import com.neuro.entity.ProductImage;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductResponse {
    String productId;
    String productName;
    String description;
    Double price;
    Integer quantity;
    String status;
    String slug;
    Set<ProductImage> productImages;
    String expirationDate;
    String parentId;

    int brandId;
    int categoryId;
    String categoryName;
    String brandName;
    double rating;
    int ratingCount;
    int soldCount;
    Double salePrice;
    int quantityLeft;
    Set<ProductResponse> productOptions;
}
