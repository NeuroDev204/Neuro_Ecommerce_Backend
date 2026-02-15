package com.neuro.controller;


import com.neuro.dto.request.user.*;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.UserResponse;
import com.neuro.dto.response.user.UpdateUserResponse;
import com.neuro.service.UserService;
import com.nimbusds.jose.JOSEException;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {

     UserService userService;

     @PutMapping
     public ApiResponse<UpdateUserResponse>  updateUser (@RequestBody @Valid UpdateUserRequest updateUserRequest)  {
          return ApiResponse.<UpdateUserResponse>builder()
                  .result(userService.updateUser(updateUserRequest))
                  .build();
     }

     @GetMapping
     public ApiResponse<List<UserResponse>> getAll() {
          return ApiResponse.<List<UserResponse>>builder()
                  .status(HttpStatus.OK.value())
                  .result(userService.getAll())
                  .build();
     }
     @GetMapping("/{id}")
     public ApiResponse<UserResponse> getById(@PathVariable String id) {
          return ApiResponse.<UserResponse>builder()
                  .status(HttpStatus.OK.value())
                  .result(userService.getById(id))
                  .build();
     }
     @DeleteMapping("/{id}")
     public ApiResponse<Void> deleteUser(@PathVariable String id) {
          userService.delete(id);
          return ApiResponse.<Void>builder()
                  .status(HttpStatus.NO_CONTENT.value())
                  .message("User deleted successfully")
                  .build();
     }


     @PutMapping("/change-password")
     public ApiResponse<String>  changePassword (@RequestBody @Valid ChangePasswordRequest changePasswordRequest)  {
          userService.changePassword(changePasswordRequest);
          return ApiResponse.<String>builder()
                  .result("Change password successful")
                  .build();
     }

     @PostMapping
     public ApiResponse<UserResponse> create(@RequestBody UserRequest request) {
          return ApiResponse.<UserResponse>builder()
                  .status(HttpStatus.OK.value())
                  .message("Tạo user thành công")
                  .result(userService.createUser(request))
                  .build();
     }

    // Search by email
    @GetMapping("/search-by-email")
    public ApiResponse<UserResponse> getUserByEmail(@RequestParam String email) {
        return ApiResponse.<UserResponse>builder()
                .status(HttpStatus.OK.value())
                .result(userService.getByEmail(email))
                .build();
    }

    // Search by name (gần đúng)
    @GetMapping("/search-by-name")
    public ApiResponse<List<UserResponse>> searchUserByName(@RequestParam String name) {
        return ApiResponse.<List<UserResponse>>builder()
                .status(HttpStatus.OK.value())
                .result(userService.searchByName(name))
                .build();
    }
    @GetMapping("/search-by-username")
    public ApiResponse<List<UserResponse>> searchUserByUserName(@RequestParam String name) {
        return ApiResponse.<List<UserResponse>>builder()
                .status(HttpStatus.OK.value())
                .result(userService.searchByUserName(name))
                .build();
    }
    @GetMapping("/search-by-phone")
    public ApiResponse<UserResponse> getUserByPhone(@RequestParam String phoneNumber) {
        return ApiResponse.<UserResponse>builder()
                .status(HttpStatus.OK.value())
                .result(userService.getByPhoneNumber(phoneNumber))
                .build();
    }

     @PutMapping("/change-user-avatar")
     public ApiResponse<String>  changeUserAvatar (@RequestBody @Valid ChangeUserAvatarRequest changeUserAvatarRequest)  {
          userService.changeUserAvatar(changeUserAvatarRequest);
          return ApiResponse.<String>builder()
                  .result("Change user avatar successful")
                  .build();
     }

     @PostMapping("/logout")
     public ApiResponse<String>  logout (@RequestBody @Valid LogoutRequest logoutRequest) throws ParseException, JOSEException {
          userService.logout(logoutRequest);
          return ApiResponse.<String>builder()
                  .result("Logout successful")
                  .build();
     }

     @PostMapping("/forgot-password")
    public ApiResponse<?> forgotPassword (@RequestBody ForgotPasswordRequest forgotPasswordRequest) {

         userService.forgotPassword(forgotPasswordRequest);
         return ApiResponse.<String>builder()
                 .result("Send email success")
                 .build();
     }

     @PostMapping("/verify-code-reset-pass")
     public ApiResponse<?> verifyCodeResetPass (@RequestBody ForgotPasswordRequest forgotPasswordRequest) {
         userService.verifyCodeResetPass(forgotPasswordRequest);
         return ApiResponse.<String>builder()
                 .result("Verify code successful")
                 .build();
     }

//    resetPasswordWithCode

    @PostMapping("/reset-password-with-code")
    public ApiResponse<?> resetPasswordWithCode (@RequestBody ForgotPasswordRequest forgotPasswordRequest) {
        userService.resetPasswordWithCode(forgotPasswordRequest);
        return ApiResponse.<String>builder()
                .result("Update password successful")
                .build();
    }

    @GetMapping("/my-account")
    public ApiResponse<UserResponse> myAccount () {

        return ApiResponse.<UserResponse>builder()
                .result(userService.myAccount())
                .build();
    }

    @PutMapping("/update-user-admin/{userId}")
    public ApiResponse<UserResponse> updateUserAdmin (@PathVariable String userId, @RequestBody @Valid UserRequest userRequest ) {

        return ApiResponse.<UserResponse>builder()
                .result(userService.updateUserAdmin(userId, userRequest))
                .build();
    }





}
