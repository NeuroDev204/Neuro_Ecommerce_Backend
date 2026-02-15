package com.neuro.service;


import com.neuro.dto.request.IntrospectRequest;
import com.neuro.dto.request.RefreshRequest;
import com.neuro.dto.request.user.LogoutRequest;
import com.neuro.dto.response.AuthResponse;
import com.neuro.dto.response.IntrospectResponse;
import com.neuro.entity.InvalidateToken;
import com.neuro.entity.User;
import com.neuro.exception.AppException;
import com.neuro.exception.TokenErrorCode;
import com.neuro.exception.UserErrorCode;
import com.neuro.repository.TokenRepository;
import com.neuro.repository.UserRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationService {

    TokenRepository tokenRepository;
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;

    @NonFinal
    @Value("${jwt.signerKey}")
    protected String SIGNER_KEY;

    @NonFinal
    @Value("${jwt.valid-duration}")
    protected long VALID_DURATION;

    @NonFinal
    @Value("${jwt.refreshable-duration}")
    protected long REFRESHABLE_DURATION;

    public String generateToken(User user) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);
        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(user.getUserId())
                .issuer("Neuro Viet Nam")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(VALID_DURATION, ChronoUnit.SECONDS).toEpochMilli()))
                .jwtID(UUID.randomUUID().toString())
                .claim("scope", buildScope(user))
                .build();
        Payload payload = new Payload(claimsSet.toJSONObject());
        JWSObject jwsObject = new JWSObject(header, payload);

        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            throw new RuntimeException(e);
        }
    }
    private SignedJWT verifyToken(String token, boolean isRefresh) throws ParseException, JOSEException {
        JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());
        SignedJWT signedJWT = SignedJWT.parse(token);
        var id = signedJWT.getJWTClaimsSet().getJWTID();
        Date expirationDate = (isRefresh)
                ? new Date(signedJWT
                .getJWTClaimsSet()
                .getIssueTime()
                .toInstant()
                .plus(REFRESHABLE_DURATION, ChronoUnit.SECONDS)
                .toEpochMilli())
                : signedJWT.getJWTClaimsSet().getExpirationTime();
        var verified = signedJWT.verify(verifier);
        var exists = tokenRepository.existsById(id);
        if(exists) {
            throw new AppException(TokenErrorCode.TOKEN_INVALIDATED);
        }
        if (!verified && expirationDate.after(new Date())) {
            throw new AppException(UserErrorCode.TOKEN_EXPIRED);
        }

        return signedJWT;
    }

    public IntrospectResponse introspect(IntrospectRequest introspectRequest) throws JOSEException, ParseException {
        var token = introspectRequest.getToken();
        boolean isValid = true;
        try {
            verifyToken(token, false);
        } catch (AppException e) {
            isValid = false;
        }
        return IntrospectResponse.builder().valid(isValid).build();
    }
    public AuthResponse refreshToken(RefreshRequest request) throws ParseException, JOSEException {
        var signJWT = verifyToken(request.getToken(), true);
        var jit = signJWT.getJWTClaimsSet().getJWTID();
        var expiryTime = signJWT.getJWTClaimsSet().getExpirationTime();
        InvalidateToken invalidatedToken =
                InvalidateToken.builder()
                        .id(jit)
                        .expiration(expiryTime)
                        .build();
        log.info("Invalidating token: {}", invalidatedToken);
        tokenRepository.save(invalidatedToken);
        var username = signJWT.getJWTClaimsSet().getSubject();
        var user =
                    userRepository.findById(username)
                            .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
        var token = generateToken(user);

        return AuthResponse.builder()
                .token(token)
                .authenticated(true)
                .build();
    }
    private String buildScope(User user) {
        StringJoiner stringJoiner = new StringJoiner(" ");
        stringJoiner.add("ROLE_"+user.getRole().getName());

        return stringJoiner.toString();
    }

    public AuthResponse login(String identifier, String password) {
        var user = userRepository.findByEmail(identifier)
                .or(() -> userRepository.findUserByPhoneNumber(identifier))
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));

        if (user.getPassword() == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new AppException(UserErrorCode.PASSWORD_ERROR);
        }

        // ở đây gọi được bình thường
        String token = generateToken(user);

        return AuthResponse.builder()
                .token(token)
                .authenticated(true)
                .build();
    }


    public void logout (LogoutRequest logoutRequest) throws ParseException, JOSEException {

        var signJWT = verifyToken(logoutRequest.getToken(), true);
        var jit = signJWT.getJWTClaimsSet().getJWTID();
        var expiryTime = signJWT.getJWTClaimsSet().getExpirationTime();

        InvalidateToken invalidateToken = tokenRepository.findById(jit).orElse(null);
        if (invalidateToken !=null) {
            throw new AppException(UserErrorCode.ACCOUNT_LOGGED_OUT);
        }

        InvalidateToken invalidatedToken =
                InvalidateToken.builder()
                        .id(jit)
                        .expiration(expiryTime)
                        .build();

        tokenRepository.save(invalidatedToken);
    }


     public String getSubFromToken (String sesionId) throws ParseException, JOSEException {
         var signJWT = verifyToken(sesionId, true);
         return signJWT.getJWTClaimsSet().getSubject();
     }
}
