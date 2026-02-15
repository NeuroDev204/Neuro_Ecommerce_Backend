package com.neuro.dto.response.statistic;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderOverviewResponse {
    long totalOrders;
    long completedOrders;
    long canceledOrders;
    double totalRevenue;
    double averageOrderValue;
}
