package com.neuro.service;


import com.neuro.entity.EmailVerificationCode;
import com.neuro.enums.UserStatus;
import com.neuro.exception.AppException;
import com.neuro.exception.EmailAuthErrorCode;
import com.neuro.repository.EmailVerificationCodeRepository;
import com.neuro.repository.UserRepository;
import com.neuro.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {
    private final EmailVerificationCodeRepository CodeVeriRepo;
    private final UserRepository userRepo;

    @Transactional
    public String genOtp(User user) {
        String otp = String.format("%06d", new Random().nextInt(999999));

        Optional<EmailVerificationCode> existing = CodeVeriRepo.findByEmail(user.getEmail());

        EmailVerificationCode code;

        if (existing.isPresent()) {
            // Update record cũ
            code = existing.get();
            code.setVerificationCode(otp);
            code.setExpirationTime(LocalDateTime.now().plusMinutes(5));
            code.setVerified(false);
            code.setResetPass(false);
            code.setUpdatedAt(LocalDateTime.now());
        } else {
            // Tạo record mới
            code = EmailVerificationCode.builder()
                    .email(user.getEmail())
                    .verificationCode(otp)
                    .expirationTime(LocalDateTime.now().plusMinutes(5))
                    .isVerified(false)
                    .user(user)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
        }

        CodeVeriRepo.save(code);

        return otp;
    }

//    public String genOtp (User user)
//    {
//        String otp = String.format("%06d", new Random().nextInt(999999));
//        CodeVeriRepo.deleteByEmail(user.getEmail());
//
//        EmailVerificationCode code = EmailVerificationCode.builder()
//                .email(user.getEmail())
//                .verificationCode(otp)
//                .expirationTime(LocalDateTime.now().plusMinutes(5) )
//                .isVerified(false)
//                .user(user)
//                .createdAt(LocalDateTime.now())
//                .updatedAt(LocalDateTime.now())
//                .build();
//
//
//        CodeVeriRepo.save(code);
//
//        return otp;
//    }

    @Transactional
    public boolean verifyOtp(String email, String otp) {
        Optional<EmailVerificationCode> codeOpt =
                CodeVeriRepo.findByEmailAndVerificationCode(email, otp);

        if (codeOpt.isEmpty()) {
            throw new AppException(EmailAuthErrorCode.OTP_INVALID);
        }

        EmailVerificationCode code = codeOpt.get();

        if (code.getExpirationTime().isBefore(LocalDateTime.now())) {
            throw new AppException(EmailAuthErrorCode.OTP_EXPIRED);
        }

        if (code.isVerified()) {
            throw new AppException(EmailAuthErrorCode.OTP_INVALID);
        }

        // Nếu hợp lệ thì cập nhật
        code.setVerified(true);
        code.setUpdatedAt(LocalDateTime.now());
        CodeVeriRepo.save(code);

        User user = code.getUser();
        user.setUserStatus(UserStatus.ACTIVE);
        user.setEmailVerified(true);
        userRepo.save(user);

        return true;
    }



}
