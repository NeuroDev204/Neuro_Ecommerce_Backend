package com.neuro.configuration;

import com.neuro.exception.AppException;
import com.neuro.exception.TokenErrorCode;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;

import java.text.ParseException;

@Component
public class CustomJwtDecoder implements JwtDecoder {

    @Value("${jwt.signerKey}")
    private String SECRET;


    @Override
    public Jwt decode(String token) throws JwtException {
        // giai ma token de lay thong tin
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            if(!signedJWT.verify(new MACVerifier(SECRET))){
                throw new AppException(TokenErrorCode.INVALID_SIGNATURE);
            }
            return new Jwt(
                    token,
                    signedJWT.getJWTClaimsSet().getIssueTime().toInstant(),
                    signedJWT.getJWTClaimsSet().getExpirationTime().toInstant(),
                    signedJWT.getHeader().toJSONObject(),
                    signedJWT.getJWTClaimsSet().getClaims());
        } catch (ParseException e) {
            throw new JwtException("Invalid token");
        } catch (JOSEException e) {
            throw new  AppException(TokenErrorCode.INVALID_SIGNATURE);
        }
    }
}
