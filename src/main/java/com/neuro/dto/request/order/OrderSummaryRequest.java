package com.neuro.dto.request.order;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderSummaryRequest
{
    private String period;       // ngày/tháng/năm
    private Long totalOrders;
    private Long totalProducts;
    private Double totalRevenue;
}
