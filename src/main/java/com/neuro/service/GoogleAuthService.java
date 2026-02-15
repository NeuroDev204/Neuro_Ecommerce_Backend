package com.neuro.service;


import com.neuro.dto.request.GoogleAuthRequest;
import com.neuro.dto.response.GoogleAuthResponse;
import com.neuro.entity.EmailVerificationCode;
import com.neuro.entity.Role;
import com.neuro.entity.User;
import com.neuro.enums.UserStatus;
import com.neuro.exception.AppException;
import com.neuro.exception.GoogleAuthErrorCode;
import com.neuro.exception.RoleErrorCode;
import com.neuro.mapper.UserMapper;
import com.neuro.repository.EmailVerificationCodeRepository;
import com.neuro.repository.RoleRepository;
import com.neuro.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Map;

import static com.neuro.enums.UserStatus.ACTIVE;
import static com.neuro.enums.UserStatus.LOCKED;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GoogleAuthService {
    UserMapper userMapper;
    private final UserRepository userRepository;

    RoleRepository roleRepository;

    AuthenticationService authenticationService;

    EmailVerificationCodeRepository emailVerificationCodeRepository;

    @NonFinal
    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String GOOGLE_CLIENT_ID;

    @NonFinal
    @Value("${spring.security.oauth2.client.registration.google.client-secret}")
    private String GOOGLE_CLIENT_SECRET;

    @NonFinal
    @Value("${spring.security.oauth2.client.registration.google.redirect-uri}")
    private String GOOGLE_REDIRECT_URI;


    public GoogleAuthResponse googleAuth(GoogleAuthRequest googleAuthRequest) {
        try {
            String tokenUrl = "https://oauth2.googleapis.com/token";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("code", googleAuthRequest.getCode());
            params.add("client_id", GOOGLE_CLIENT_ID);
            params.add("client_secret", GOOGLE_CLIENT_SECRET);
            params.add("redirect_uri", GOOGLE_REDIRECT_URI);
            params.add("grant_type", "authorization_code");

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<Map> response = restTemplate.postForEntity(tokenUrl, request, Map.class);
            Map<String, Object> tokenData = response.getBody();

            String accessTokenGG = (String) tokenData.get("access_token");
            String idToken = (String) tokenData.get("id_token");

            // Option 1: Lấy user info bằng access token (như bạn làm)
            String userInfoUrl = "https://www.googleapis.com/oauth2/v3/userinfo?access_token=" + accessTokenGG;
            ResponseEntity<Map> userResponse = restTemplate.getForEntity(userInfoUrl, Map.class);
            Map<String, Object> userInfo = userResponse.getBody();

            String googleId = (String) userInfo.get("sub");
            String email = (String) userInfo.get("email");

            User user = userRepository.findByGoogleId(googleId);
            User user1 = userRepository.findByEmail(email).orElse(null);
//            tk da ton tai voi email va khong co google id
            String token = null;
            if (user1 != null && user1.getGoogleId() == null) {
                user1.setGoogleId(googleId);
                user1.setEmailVerified(true);
                EmailVerificationCode emailVerificationCode = user1.getEmailVerificationCode();
                if (!emailVerificationCode.isVerified()) {
                    user1.setUserStatus(ACTIVE);
                    emailVerificationCode.setVerified(true);
                    emailVerificationCodeRepository.save(emailVerificationCode);

                } else if (user1.getUserStatus() == LOCKED){
                    throw new AppException(GoogleAuthErrorCode.ACCOUNT_LOCKED);
                }
                userRepository.save(user1);
                token = authenticationService.generateToken(user1);
            }
//            tk moi
           else if (user == null) {
                user = handleSaveNewAccount(userInfo);
                token = authenticationService.generateToken(user);
            }
//            tk cu bi khoa
            else if (user.getUserStatus() != UserStatus.ACTIVE ) {
                throw new AppException(GoogleAuthErrorCode.ACCOUNT_LOCKED);
            }

            if (user !=null) {
                token = authenticationService.generateToken(user);
            } else if (user1 != null) {
                token = authenticationService.generateToken(user1);
            }



            return GoogleAuthResponse.builder()
                    .token(token)
                    .build();
        } catch (Exception e) {


            throw new AppException(GoogleAuthErrorCode.UNAUTHENTICATED_GOOGLE);
        }

    }


    public User handleSaveNewAccount (Map<String, Object> userInfo ) {
        String email = (String) userInfo.get("email");
        String googleId = (String) userInfo.get("sub");
        String fullName = (String) userInfo.get("name");            // Tên đầy đủ
        String pictureUrl = (String) userInfo.get("picture");

        Role role = roleRepository.findByName("CLIENT")
                .orElseThrow(() -> new AppException(RoleErrorCode.ROLE_NOT_FOUND));

        User user = new User();
        user.setGoogleId(googleId);
        user.setEmail(email);
        user.setUserName(email);
        user.setName(fullName);
        user.setImageUrl(pictureUrl);
        user.setUserStatus(UserStatus.ACTIVE);
        user.setCreatedAt(LocalDateTime.now());
        user.setEmailVerified(true);
        user.setPassword("");
        user.setRole(role);

        try {

          return   userRepository.save(user);
        } catch (Exception e) {
            throw new AppException(GoogleAuthErrorCode.SAVE_USER_FAIL);
        }

    }

}