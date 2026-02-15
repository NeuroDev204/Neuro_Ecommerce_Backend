package com.neuro.service;

import com.neuro.dto.request.user.*;
import com.neuro.dto.response.AuthResponse;
import com.neuro.dto.response.user.UpdateUserResponse;
import com.neuro.dto.response.UserResponse;
import com.neuro.entity.EmailVerificationCode;
import com.neuro.entity.Role;
import com.neuro.entity.User;
import com.neuro.enums.UserStatus;
import com.neuro.exception.*;
import com.neuro.mapper.UserMapper;
import com.neuro.repository.EmailVerificationCodeRepository;
import com.neuro.repository.RoleRepository;
import com.neuro.repository.UserRepository;
import com.nimbusds.jose.JOSEException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserService {

    UserRepository userRepository;
    UserMapper userMapper;
    PasswordEncoder passwordEncoder;
    AuthenticationService authenticationService;
    RoleRepository roleRepository;
    EmailVerificationService emailVerificationService;
    EmailService emailService;
    EmailVerificationCodeRepository emailVerificationCodeRepository;

    public UpdateUserResponse updateUser(UpdateUserRequest updateUserRequest) {
        var context = SecurityContextHolder.getContext();
        String Id = context.getAuthentication().getName();
        User user = userRepository.findById(Id).orElseThrow(() ->  new AppException(UserErrorCode.USER_NOT_EXISTED));
        userMapper.toUserFromUpdateUserRequest(user, updateUserRequest);

        try {
            userRepository.save(user);

        } catch (Exception e) {
            throw  new AppException(UserErrorCode.UPDATE_USER_FAIL);
        }

        return userMapper.toUpdateUserResponse(user);
    }
    public UserResponse getByEmail(String email) {
        User user = userRepository.findByEmailAndUserStatus(email,UserStatus.ACTIVE )
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
        return userMapper.toUserResponse(user);
    }


    public List<UserResponse> searchByName(String name) {
        List<User> users = userRepository.findByNameContainingIgnoreCaseAndUserStatus(name,UserStatus.ACTIVE);
        if (users.isEmpty()) {
            throw new AppException(UserErrorCode.USER_NOT_EXISTED);
        }
        return users.stream().map(userMapper::toUserResponse).toList();
    }
    public List<UserResponse> searchByUserName(String userName) {
        List<User> users = userRepository.findByUserNameContainingIgnoreCaseAndUserStatus(userName, UserStatus.ACTIVE);
        if (users.isEmpty()) {
            throw new AppException(UserErrorCode.USER_NOT_EXISTED);
        }
        return users.stream().map(userMapper::toUserResponse).toList();
    }
    public UserResponse getByPhoneNumber(String phoneNumber) {
        User user = userRepository.findByPhoneNumberAndUserStatus(phoneNumber,UserStatus.ACTIVE )
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
        return userMapper.toUserResponse(user);
    }
    public void changePassword (ChangePasswordRequest changePasswordRequest) {
        var context = SecurityContextHolder.getContext();
        String Id = context.getAuthentication().getName();
        User user = userRepository.findById(Id).orElseThrow(() ->  new AppException(UserErrorCode.USER_NOT_EXISTED));

        if (user.getPassword() != null) {
            boolean authenticated =passwordEncoder.matches(changePasswordRequest.getOldPassword(), user.getPassword());
            if (!authenticated) {
                throw new AppException(UserErrorCode.PASSWORD_ERROR);
            }
        }


        if (!changePasswordRequest.getNewPassword().equals(changePasswordRequest.getRePassword())){
            throw new AppException(UserErrorCode.PASSWORD_DONT_MATCH);
        }

        user.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));

        try {
            userRepository.save(user);
        } catch (Exception e) {
            throw  new AppException(UserErrorCode.UPDATE_USER_FAIL);
        }

    }

    public List<UserResponse> getAll() {
        // Chỉ lấy user đang ACTIVE
        return userRepository.findByUserStatus(UserStatus.ACTIVE)
                .stream()
                .map(userMapper::toUserResponse)
                .toList();
    }

    public UserResponse getById (String id)
    {
        User user = userRepository.findById(id).orElseThrow(()-> new AppException(UserErrorCode.USER_NOT_EXISTED));
        return userMapper.toUserResponse(user);
    }

    public void delete(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));

        // Chuyển trạng thái sang DELETED thay vì xoá cứng
        user.setUserStatus(UserStatus.LOCKED);

        try {
            userRepository.save(user);
        } catch (Exception e) {
            throw new AppException(UserErrorCode.UPDATE_USER_FAIL);
        }
    }




//    public UserResponse createUser(UserRequest request, Authentication authentication) {
//        // lấy user đang đăng nhập
//        String currentEmail = authentication.getName();
//        User currentUser = userRepository.findByEmail(currentEmail)
//                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_FOUND));
//
//        String currentRole = currentUser.getRole().getName(); // roleName là "ADMIN", "STAFF", "USER"
//
//        // Nếu current là USER → cấm tạo
//        if (currentRole.equals("USER")) {
//            throw new AppException(RoleErrorCode.ROLE_NOT_PERMIT);
//        }
//
//        // Lấy role mà muốn gán cho user mới
//        Role requestedRole = roleRepository.findByName(request.getRoleName())
//                .orElseThrow(() -> new AppException(RoleErrorCode.ROLE_NOT_FOUND));
//
//        // Nếu current là STAFF → chỉ được tạo USER
//        if (currentRole.equals("STAFF") && !requestedRole.getName().equals("USER")) {
//            throw new AppException(RoleErrorCode.ROLE_NOT_PERMIT);
//        }
//
//        // Nếu current là ADMIN → được phép tạo bất kỳ role nào
//        User user = userMapper.toEntity(request);
//        user.setRole(requestedRole);
//
//        return userMapper.toUserResponse(userRepository.save(user));
//    }

    public UserResponse createUser(UserRequest request) {
        // check email trùng
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new AppException(UserErrorCode.USER_EXISTS);
        }

        // lấy role từ DB theo roleId
//        Role role = roleRepository.findById(Integer.parseInt(request.getRoleId()))
//                .orElseThrow(() -> new AppException(RoleErrorCode.ROLE_NOT_FOUND));

        Role role = switch (request.getRoleId().toUpperCase()) {
            case "ADMIN" -> roleRepository.findByName("ADMIN")
                    .orElseThrow(() -> new AppException(RoleErrorCode.ROLE_NOT_FOUND));
            case "CLIENT" -> roleRepository.findByName("CLIENT")
                    .orElseThrow(() -> new AppException(RoleErrorCode.ROLE_NOT_FOUND));
            case "STAFF" -> roleRepository.findByName("STAFF")
                    .orElseThrow(() -> new AppException(RoleErrorCode.ROLE_NOT_FOUND));
            default -> throw new AppException(RoleErrorCode.ROLE_NOT_FOUND);
        };

        // map từ request sang entity
        User user = userMapper.toEntity(request);
        user.setRole(role);
        user.setCreatedAt(LocalDateTime.now());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // mặc định user mới là ACTIVE
        user.setUserStatus(UserStatus.ACTIVE);

        return userMapper.toUserResponse(userRepository.save(user));
    }


//    public UserResponse create(UserRequest request) {
//        if (userRepository.existsByEmail(request.getEmail())) {
//            throw new AppException(UserErrorCode.USER_EXISTS);
//        }
//
//        Role role = roleRepository.findById(request.getRoleId())
//                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));
//
//        User user = userMapper.toEntity(request, role);
//        user.setPassword(passwordEncoder.encode(request.getPassword()));
//
//        return userMapper.toResponse(userRepository.save(user));
//    }



    public void changeUserAvatar (ChangeUserAvatarRequest changeUserAvatarRequest) {
        var context = SecurityContextHolder.getContext();
        String Id = context.getAuthentication().getName();
        User user = userRepository.findById(Id).orElseThrow(() ->  new AppException(UserErrorCode.USER_NOT_EXISTED));
        user.setAvatarUrl(changeUserAvatarRequest.getImageUrl());

        try {
            userRepository.save(user);
        } catch (Exception e) {
            throw  new AppException(UserErrorCode.UPDATE_USER_FAIL);
        }
    }

    public void logout (LogoutRequest logoutRequest) throws ParseException, JOSEException {
        authenticationService.logout(logoutRequest);
    }

    

    public void forgotPassword (ForgotPasswordRequest forgotPasswordRequest) {
        if (forgotPasswordRequest.getEmail() == null) {
            throw new AppException(UserErrorCode.USER_NOT_EXISTED);
        }

        User user = userRepository.findByEmail(forgotPasswordRequest.getEmail()).orElseThrow(() ->  new AppException(UserErrorCode.USER_NOT_EXISTED));
        String otp = emailVerificationService.genOtp(user);
        emailService.sendOtp(forgotPasswordRequest.getEmail(), otp);


    }

    public void verifyCodeResetPass (ForgotPasswordRequest forgotPasswordRequest) {

        if (forgotPasswordRequest.getEmail() == null || forgotPasswordRequest.getCode() == null) {
            throw new AppException(UserErrorCode.USER_NOT_EXISTED);
        }

        emailVerificationService.verifyOtp(forgotPasswordRequest.getEmail(), forgotPasswordRequest.getCode());

    }

    public void resetPasswordWithCode (ForgotPasswordRequest forgotPasswordRequest) {
        if (forgotPasswordRequest.getEmail() == null || forgotPasswordRequest.getCode() == null || forgotPasswordRequest.getPassword() == null) {
            throw new AppException(UserErrorCode.USER_NOT_EXISTED);
        }

        User user = userRepository.findByEmail(forgotPasswordRequest.getEmail())
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));

        EmailVerificationCode emailVerificationCode = user.getEmailVerificationCode();


        if (!emailVerificationCode.isVerified()) {
            throw new AppException(UserErrorCode.OTP_NOT_VERIFY);
        }

        if (emailVerificationCode.isResetPass()) {
            throw new AppException(UserErrorCode.OTP_IS_USED);
        }

        if (!emailVerificationCode.getVerificationCode().equals(forgotPasswordRequest.getCode())){
            throw new AppException(UserErrorCode.OTP_NOT_CORRECT);
        }

        user.setPassword(passwordEncoder.encode(forgotPasswordRequest.getPassword()));
        userRepository.save(user);

        emailVerificationCode.setResetPass(true);
        emailVerificationCodeRepository.save(emailVerificationCode);

    }

    public UserResponse myAccount () {
        var context = SecurityContextHolder.getContext();
        String Id = context.getAuthentication().getName();
        User user = userRepository.findById(Id).orElseThrow(() ->  new AppException(UserErrorCode.USER_NOT_EXISTED));
        UserResponse userResponse = userMapper.toUserResponse(user);
        userResponse.setCountCart(user.getCartItems().size());
        return userResponse;
    }

    public  UserResponse updateUserAdmin (String userId, UserRequest userRequest) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->  new AppException(UserErrorCode.USER_NOT_EXISTED));

        userMapper.toUserFromUserRequest(user, userRequest);
//        user.setPassword(xpasswordEncoder.encode(user.getPassword()));


        Role role = switch (userRequest.getRoleId().toUpperCase()) {
            case "ADMIN" -> roleRepository.findByName("ADMIN")
                    .orElseThrow(() -> new AppException(RoleErrorCode.ROLE_NOT_FOUND));
            case "CLIENT" -> roleRepository.findByName("CLIENT")
                    .orElseThrow(() -> new AppException(RoleErrorCode.ROLE_NOT_FOUND));
            case "STAFF" -> roleRepository.findByName("STAFF")
                    .orElseThrow(() -> new AppException(RoleErrorCode.ROLE_NOT_FOUND));
            default -> throw new AppException(RoleErrorCode.ROLE_NOT_FOUND);
        };

        user.setRole(role);

        if (userRequest.getPassword() != null ) {
            if (!userRequest.getPassword().matches(Regex.PASSWORD)) {
                throw new AppException(InValidErrorCode.PASSWORD_INVALID);
            }
            user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        }

        return userMapper.toUserResponse(userRepository.save(user));
    }




}
