package com.neuro.dto.response.user;


import com.neuro.enums.SexStatus;
import com.neuro.exception.Regex;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateUserResponse {

    String name;
    SexStatus sex;
    LocalDateTime birthday;
}
