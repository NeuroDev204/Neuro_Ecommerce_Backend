package com.neuro.dto.request.product;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BulkProductImportRequest {
    private String productName;
    private String description;
    private Double price;
    private Integer quantity;
    private String status;
    private String slug;
    private String categoryName;
    private String brandName;
    private String expirationDate;
}
