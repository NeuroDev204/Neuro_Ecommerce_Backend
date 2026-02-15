package com.neuro.dto.request;

import com.neuro.exception.ErrorCode;
import com.neuro.exception.Regex;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PhoneRegisterRequest {
    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(
            regexp = Regex.PHONE_NUMBER,
            message = "VALIDATION_PHONE"
    )
    String phoneNumber;
    @NotBlank(message = "Tên người dùng không được để trống")
    String userName;
    @NotBlank(message = "Mật khẩu không được để trống")
    String password;
}
