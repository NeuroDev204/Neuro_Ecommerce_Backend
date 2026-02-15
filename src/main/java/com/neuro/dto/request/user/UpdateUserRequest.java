package com.neuro.dto.request.user;

import com.neuro.enums.SexStatus;
import com.neuro.exception.Regex;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateUserRequest {


    String name;

    @Pattern(regexp = Regex.SEX, message = "SEX_INVALID")
    String sex;

    LocalDateTime birthday;

}
