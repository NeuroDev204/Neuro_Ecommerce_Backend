package com.neuro.service;


import com.neuro.dto.request.EmailRegisterRequest;
import com.neuro.dto.response.EmailRegisterResponse;
import com.neuro.entity.Role;
import com.neuro.entity.User;
import com.neuro.enums.UserStatus;
import com.neuro.exception.AppException;
import com.neuro.exception.EmailAuthErrorCode;
import com.neuro.mapper.UserMapper;
import com.neuro.repository.RoleRepository;
import com.neuro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
public class EmailAuthService {
    private final UserRepository userRepo;
    private final EmailService emailService;
    private final EmailVerificationService emailVerificationService;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private  final RoleRepository roleRepo;

    public EmailRegisterResponse  registerByEmail(EmailRegisterRequest request) {
        if (userRepo.existsByEmail(request.getEmail())) {
            throw new AppException(EmailAuthErrorCode.EMAIL_EXISTS);
        }

        User user = userMapper.toUserEmail(request);
        user.setName(request.getUserName());
        user.setUserStatus(UserStatus.LOCKED);
        user.setEmailVerified(false);

        Role defaultRole = roleRepo.findByName("CLIENT")
                .orElseThrow(() -> new RuntimeException("Default role not found"));
        user.setRole(defaultRole);

        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userRepo.save(user);



//        User user = User.builder()
//                .userName(request.getUserName())
//                .name(request.getUserName())
//                .email(request.getEmail())
//                .password(passwordEncoder.encode(request.getPassword()))
//                .phoneNumber(null)
//                .avatarUrl(null)
//                .userStatus(ACTIVE)
//                .emailVerified(false)
//                .createdAt(LocalDateTime.now())
//                .updatedAt(LocalDateTime.now())
//                .build();


        String otp = emailVerificationService.genOtp(user);
        System.out.println("This is otp" + otp);
        emailService.sendOtp(user.getEmail(), otp);


        return userMapper.toRegisterRes(user);
    }
    public void resendOtp(String email) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new AppException(EmailAuthErrorCode.USER_NOT_FOUND));

        if (user.isEmailVerified()) {
            throw new AppException(EmailAuthErrorCode.EMAIL_ALREADY_VERIFIED);
        }

        // Generate new OTP (có thể xoá OTP cũ hoặc override)
        String otp = emailVerificationService.genOtp(user);

        // Gửi OTP mới
        emailService.sendOtp(user.getEmail(), otp);
    }

    public boolean verifyOtp(String email, String otp) {
        return emailVerificationService.verifyOtp(email, otp);
    }
}
