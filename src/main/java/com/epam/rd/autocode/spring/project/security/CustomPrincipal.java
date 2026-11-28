package com.epam.rd.autocode.spring.project.security;

import lombok.*;

import java.security.Principal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class CustomPrincipal implements Principal {
    private String email;
    private String name;
}