package com.neuro.service;

import com.neuro.dto.request.PhoneLoginRequest;
import com.neuro.dto.request.PhoneRegisterRequest;
import com.neuro.dto.response.AuthResponse;
import com.neuro.dto.response.UserResponse;
import com.neuro.entity.Role;
import com.neuro.entity.User;
import com.neuro.enums.UserStatus;
import com.neuro.exception.*;
import com.neuro.mapper.UserMapper;
import com.neuro.repository.RoleRepository;
import com.neuro.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PhoneAuthenticationService {

    UserRepository userRepository;
    UserMapper userMapper;
    PasswordEncoder passwordEncoder;
    RoleRepository roleRepository;
    AuthenticationService authenticationService;


    public UserResponse registerWithPhoneNumber(PhoneRegisterRequest phoneRegisterRequest) {
        User user = userMapper.toUser(phoneRegisterRequest);
        user.setPassword(passwordEncoder.encode(phoneRegisterRequest.getPassword()));
        user.setName("");
        user.setUserStatus(UserStatus.ACTIVE);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        Role role = roleRepository.findByName("CLIENT")
                .orElseThrow(() -> new AppException(RoleErrorCode.ROLE_NOT_FOUND));
        user.setRole(role);
        if(userRepository.existsUserByPhoneNumber(user.getPhoneNumber())) {
            throw new AppException(UserErrorCode.PHONE_NUMBER_ALREADY_EXISTS);
        }
        userRepository.save(user);
        return userMapper.toUserResponse(user);
    }
    public AuthResponse loginWithPhoneNumber(PhoneLoginRequest phoneLoginRequest){
        User user = userRepository.findUserByPhoneNumber(phoneLoginRequest.getPhoneNumber())
                .orElseThrow(() ->new AppException(UserErrorCode.USER_NOT_EXISTED));
        boolean authenticated =passwordEncoder.matches(phoneLoginRequest.getPassword(), user.getPassword());
        if(!authenticated) {
            throw new AppException(UserErrorCode.PASSWORD_INCORRECT);
        }
        var token = authenticationService.generateToken(user);
        return AuthResponse.builder()
                .authenticated(true)
                .token(token)
                .build();

    }

}
