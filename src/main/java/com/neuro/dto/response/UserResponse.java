package com.neuro.dto.response;

import com.neuro.entity.Address;
import com.neuro.entity.Role;
import com.neuro.enums.SexStatus;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponse {
    String userId;
    String userName;
    String email;
    String emailVerified;
    String name;
    String phoneNumber;
    String avatarUrl;
    String userStatus;
    Role role;
    LocalDateTime birthday;
    String createdAt;
    String updatedAt;
    SexStatus sex;
    Set<Address> addresses;
    int countCart;

}
