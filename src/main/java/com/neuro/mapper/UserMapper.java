package com.neuro.mapper;



import com.neuro.dto.request.EmailRegisterRequest;
import com.neuro.dto.request.PhoneRegisterRequest;
import com.neuro.dto.request.user.UpdateUserRequest;
import com.neuro.dto.request.user.UserRequest;
import com.neuro.dto.response.UserResponse;
import com.neuro.dto.response.EmailRegisterResponse;
import com.neuro.dto.response.user.UpdateUserResponse;
import com.neuro.entity.Role;
import com.neuro.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {

   User toUser(PhoneRegisterRequest phoneRegisterRequest);
   UserResponse toUserResponse(User user);

   void toUserFromUpdateUserRequest(@MappingTarget User user, UpdateUserRequest updateUserRequest);
   UpdateUserResponse toUpdateUserResponse(User user);
   User toUserEmail(EmailRegisterRequest emailRegisterRequest);
   EmailRegisterResponse toRegisterRes (User user);

   User toEntity(UserRequest request);

   @Mapping(target = "email", ignore = true)
   @Mapping(target = "password", ignore = true)
   void toUserFromUserRequest(@MappingTarget User user, UserRequest userRequest);
}
