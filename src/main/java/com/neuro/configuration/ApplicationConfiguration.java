package com.neuro.configuration;

import com.neuro.entity.Role;
import com.neuro.entity.User;
import com.neuro.enums.UserStatus;
import com.neuro.repository.RoleRepository;
import com.neuro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class ApplicationConfiguration {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    @Bean
    ApplicationRunner init() {
        return args -> {
            if (roleRepository.count() == 0) {
                log.info("Initializing default roles...");
                roleRepository.save(Role.builder()
                        .name("CLIENT")
                        .build());
                roleRepository.save(Role.builder()
                        .name("ADMIN")
                        .build());
                roleRepository.save(Role.builder()
                        .name("STAFF")
                        .build());
                log.info("Default roles initialized successfully.");
            } else {
                log.info("Default roles already exist, skipping initialization.");
            }
                if(userRepository.findByUserName("admin").isPresent()) {
                log.info("Default roles already exist, skipping initialization.");
            }else{
                Role role = roleRepository.findByName("ADMIN").get();
                userRepository.save(User.builder()
                                .name("admin")
                                .phoneNumber("0970285055")
                                .email("neuro@gmail.com")
                                .password(passwordEncoder.encode("admin"))
                                .userName("admin")
                                .userStatus(UserStatus.ACTIVE)
                                .role(role)
                        .build());
                log.info("Default admin initialized successfully with username password: admin.");
            }
        };
    }
}
