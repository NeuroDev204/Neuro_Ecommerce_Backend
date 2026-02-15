package com.neuro.dto.request;

import com.neuro.exception.Regex;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PhoneLoginRequest {
    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(
            regexp = Regex.PHONE_NUMBER,
            message = "VALIDATION_PHONE"
    )
    String phoneNumber;
    @NotBlank(message = "Mật khẩu không được để trống")
    String password;
}
