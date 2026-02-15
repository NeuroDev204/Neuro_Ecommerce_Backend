package com.neuro.dto.request.product;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductImageRequest {
    String imageUrl;      // bắt buộc
    Boolean isThumbnail;  // tuỳ chọn (nếu null thì mặc định false)
}