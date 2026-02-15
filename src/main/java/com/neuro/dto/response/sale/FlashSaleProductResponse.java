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
public class FlashSaleProductResponse {
    Integer flashSaleProductId;
    Integer quantityLimit;
    int soldCount;
    Double discountPercent;
    String flashSaleId;
    String productId;
    String productName;
}