package com.neuro.dto.response.sale;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FlashSaleResponse {
    String flashSaleId;
    String flashSaleName;
    LocalDateTime startDate;
    LocalDateTime endDate;
    List<FlashSaleProductResponse> products;
}