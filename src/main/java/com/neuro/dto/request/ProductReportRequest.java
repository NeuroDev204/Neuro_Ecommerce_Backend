package com.neuro.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductReportRequest {
    private String productId;
    private String productName;
    private Long totalQuantity;
    private Double totalRevenue;
}
