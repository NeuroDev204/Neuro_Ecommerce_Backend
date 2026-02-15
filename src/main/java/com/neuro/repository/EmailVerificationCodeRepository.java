package com.neuro.repository;

import com.neuro.entity.EmailVerificationCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmailVerificationCodeRepository extends JpaRepository<EmailVerificationCode, String> {
    Optional<EmailVerificationCode> findByEmailAndVerificationCode(String email , String verificationCode);
    Optional<EmailVerificationCode> findByEmail(String email);
    void deleteByEmail(String email);
}
