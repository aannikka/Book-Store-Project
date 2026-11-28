package com.epam.rd.autocode.spring.project.security;

import lombok.*;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@Builder(toBuilder = true)
public class TokenDetails {
    private String userEmail;
    private String token;
    private Date issuedAt;
    private Date expiresAt;
}