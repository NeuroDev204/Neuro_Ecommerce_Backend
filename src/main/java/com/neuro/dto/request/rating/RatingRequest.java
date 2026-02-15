package com.neuro.dto.request.rating;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RatingRequest {
    private String userId;
    private String productId;
    private Integer rating;
    private String comment;
    private Integer parentId; // optional cho reply
}
