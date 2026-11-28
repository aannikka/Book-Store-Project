package com.epam.rd.autocode.spring.project.security;

import io.jsonwebtoken.Claims;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;

public class UserAuthenticationBearer {

    public static Optional<Authentication> create(VerificationResult verificationResult) {
        Claims claims = verificationResult.getClaims();
        String subject = claims.getSubject();
        String role = claims.get("ROLE", String.class);
        String name = claims.get("name", String.class);

        if(subject == null || role == null || name == null) {
            return Optional.empty();
        }

        List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(role));
        CustomPrincipal principal = new CustomPrincipal(subject, name);

        return Optional.of(new UsernamePasswordAuthenticationToken(principal, null, authorities));
    }
}
