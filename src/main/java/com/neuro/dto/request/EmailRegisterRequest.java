package com.neuro.dto.request;

import com.neuro.exception.Regex;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class EmailRegisterRequest  {

    @NotBlank(message = "NOT_BLANK")
    @Size (min = 3, max = 30, message = "MAX_LONG")
    private String userName;

    @Email(message= "Email is invalid")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank (message = "Password is required")
    @Pattern(regexp = Regex.PASSWORD, message = "PASSWORD_INVALID")
    private String password;



}
