package com.neuro.dto.response;


import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
//@FieldDefaults(level = AccessLevel.PRIVATE)

public class EmailRegisterResponse
{
    private String userId;
    private String userName;
    private String email;

    @Builder.Default
    private boolean emailVerified = false;
//    private String accessToken; // JWT hoặc session token

}
