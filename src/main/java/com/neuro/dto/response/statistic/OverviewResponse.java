package com.neuro.dto.response.statistic;


import com.neuro.dto.response.sale.FlashSaleProductResponse;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OverviewResponse {
    long totalUsers;
    long newUsers;
    long totalOrders;
    long newOrders;
    double totalRevenue;
    long totalBlogs;
    long totalActiveCategories;
    long totalFlashSales;
}
