package com.epam.rd.autocode.spring.project.security;

import com.epam.rd.autocode.spring.project.exception.UnauthenticatedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;

@Component
public class JwtHandler {

    private final SecretKey key;

    public JwtHandler(@Value("${jwt.secret}") String secret) {
        byte[] bytes = Base64.getEncoder().encode(secret.getBytes(StandardCharsets.UTF_8));
        this.key = Keys.hmacShaKeyFor(bytes);
    }

    private Claims getClaimsFromToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Optional<VerificationResult> verifyJWT(String accessToken) {
        try {
            Claims claims = getClaimsFromToken(accessToken);
            return Optional.of(new VerificationResult(claims, accessToken));
        } catch (ExpiredJwtException e) {
            throw new UnauthenticatedException("JWT token has expired");
        } catch (JwtException | IllegalArgumentException e) {
            throw new UnauthenticatedException("Invalid JWT token signature or format");
        }
    }
}