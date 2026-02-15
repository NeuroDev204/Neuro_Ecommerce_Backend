package com.neuro.dto.request.product;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateProductRequest {
    String productName;
    String description;
    Double price;
    Integer quantity;
    String status;
    String slug;
    Set<ProductImageRequest> productImages;
    String expirationDate;
    Integer categoryId;
    Integer brandId;
    String parentId;
}