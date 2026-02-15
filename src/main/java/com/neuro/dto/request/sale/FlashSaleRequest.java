package com.neuro.dto.request.sale;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FlashSaleRequest {
    String flashSaleName;
    String userId; // người tạo
    LocalDateTime startDate;
    LocalDateTime endDate;
    List<FlashSaleProductRequest> products;
}

