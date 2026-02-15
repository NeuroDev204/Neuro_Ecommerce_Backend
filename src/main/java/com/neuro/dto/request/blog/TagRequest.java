package com.neuro.dto.request.blog;


import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TagRequest {

    @NotBlank(message = "NOT_BLANK")
    String tagName;

    @NotBlank(message = "NOT_BLANK")
    String slug;
}
