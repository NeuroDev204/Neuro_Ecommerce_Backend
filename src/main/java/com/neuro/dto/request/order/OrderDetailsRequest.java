package com.neuro.dto.request.order;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderDetailsRequest {
    private String orderId;
    private String createdAt;
    private String customerName;
    private String customerEmail;
    private String phoneNumber;
    private double totalAmount;
    private String status;
    private List<OrderItemRequest> items;
}
