package com.neuro.dto.response.rating;
import lombok.*;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class RatingResponse {
    private Integer ratingId;
    private String userName;
    private String productName;
    private Integer rating;
    private String comment;
    private String createdAt;
    private Integer parentId;
}
