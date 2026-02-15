package com.neuro.dto.response.statistic;


import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TopProductResponse {
    String productId;
    String productName;
    long totalSold;
    double totalRevenue;
    String linkImg;
    String categoryName;
}