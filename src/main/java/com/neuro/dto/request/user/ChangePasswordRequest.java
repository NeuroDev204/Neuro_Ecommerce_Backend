package com.neuro.dto.request.user;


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
public class ChangePasswordRequest {


    @NotBlank(message = "NOT_BLANK")
    String oldPassword;

    @Pattern(regexp = Regex.PASSWORD, message = "PASSWORD_INVALID")
    String newPassword;

    @Pattern(regexp = Regex.PASSWORD, message = "PASSWORD_INVALID")
    String rePassword;



}
