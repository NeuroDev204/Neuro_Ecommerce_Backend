package com.neuro.dto.request.user;

import com.neuro.enums.SexStatus;
import com.neuro.enums.UserStatus;
import com.neuro.exception.Regex;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserRequest {

    @NotBlank(message = "NOT_BLANK")
    private String userName;

    @Email
    private String email;

    private String password;

    @NotBlank(message = "NOT_BLANK")
    private String name;

    private SexStatus sex;

    private LocalDateTime birthday;

    @Pattern(
            regexp = Regex.PHONE_NUMBER,
            message = "VALIDATION_PHONE"
    )
    private String phoneNumber;

//    @NotBlank(message = "NOT_BLANK")
    private String avatarUrl;

    private UserStatus userStatus;

    private String roleId; // để gán role

}
