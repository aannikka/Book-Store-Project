package com.epam.rd.autocode.spring.project.conf;

import com.epam.rd.autocode.spring.project.security.JwtCookieFilter;
import com.epam.rd.autocode.spring.project.security.RateLimiterFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@EnableMethodSecurity
@EnableWebSecurity
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtCookieFilter jwtCookieFilter;
    private final RateLimiterFilter rateLimiterFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/login",
                                "/register",
                                "/error",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico"
                        ).permitAll()

                        .requestMatchers(
                                "/api/v1/books/add",
                                "/api/v1/books/edit/**",
                                "/api/v1/books/delete/**"
                        ).hasAuthority("ROLE_EMPLOYEE")

                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/books/**").permitAll()

                        .requestMatchers(
                                "/api/v1/clients/**",
                                "/api/v1/employees/**",
                                "/api/v1/orders",
                                "/api/v1/orders/my-confirmed",
                                "/api/v1/orders/confirm/**"
                        ).hasAuthority("ROLE_EMPLOYEE")

                        .requestMatchers(
                                "/cart/**",
                                "/api/v1/orders/my",
                                "/profile/delete"
                        ).hasAuthority("ROLE_CUSTOMER")

                        .anyRequest().authenticated()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .deleteCookies("jwt")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .addFilterBefore(jwtCookieFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(rateLimiterFilter, JwtCookieFilter.class);

        return http.build();
    }
}