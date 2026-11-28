package com.epam.rd.autocode.spring.project.security;

import io.jsonwebtoken.Claims;
import lombok.*;

@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class VerificationResult {
    private Claims claims;
    private String token;
}