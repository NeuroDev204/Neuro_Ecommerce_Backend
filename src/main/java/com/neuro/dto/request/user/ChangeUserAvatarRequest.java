package com.neuro.dto.request.user;


import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChangeUserAvatarRequest {

    @NotBlank(message = "NOT_BLANK")
    String imageUrl;

}
