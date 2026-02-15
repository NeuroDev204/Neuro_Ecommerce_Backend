package com.neuro.dto.request.product;

import com.neuro.entity.ProductImage;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateProductOptionRequest {
    String productName;
    String description;
    Double price;
    Integer quantity;
    String status;
    String slug;
    Set<ProductImage> productImages;
    String expirationDate;
    Integer categoryId;
    Integer brandId;
}
