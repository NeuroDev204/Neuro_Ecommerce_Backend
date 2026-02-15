package com.neuro.dto.request.order;

import com.neuro.enums.OrderStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderChangeStatusRequest {

    OrderStatus orderStatus;
}
