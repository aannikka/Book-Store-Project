package com.epam.rd.autocode.spring.project.security;

import com.epam.rd.autocode.spring.project.exception.UnauthenticatedException;
import com.epam.rd.autocode.spring.project.service.impl.ClientBlockService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class JwtCookieFilter extends OncePerRequestFilter {

    private final JwtHandler jwtHandler;
    private final ClientBlockService clientBlockService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        String token = extractTokenFromCookie(request);

        if (token != null) {
            try {
                jwtHandler.verifyJWT(token)
                        .flatMap(UserAuthenticationBearer::create)
                        .ifPresent(auth -> {
                            if (auth.getPrincipal() instanceof CustomPrincipal principal
                                    && clientBlockService.isBlocked(principal.getEmail())) {
                                SecurityContextHolder.clearContext();
                                clearJwtCookie(response);
                                return;
                            }
                            SecurityContextHolder.getContext().setAuthentication(auth);
                        });
            } catch (UnauthenticatedException e) {
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }

    private void clearJwtCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie("jwt", "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
    }

    private String extractTokenFromCookie(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        return Arrays.stream(request.getCookies())
                .filter(cookie -> "jwt".equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }
}