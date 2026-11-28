    package com.epam.rd.autocode.spring.project.security;

    import com.epam.rd.autocode.spring.project.exception.AuthException;

    import com.epam.rd.autocode.spring.project.model.User;
    import com.epam.rd.autocode.spring.project.repo.UserRepository;
    import com.epam.rd.autocode.spring.project.service.impl.ClientBlockService;
    import io.jsonwebtoken.Jwts;
    import io.jsonwebtoken.security.Keys;
    import org.springframework.beans.factory.annotation.Value;
    import org.springframework.security.crypto.password.PasswordEncoder;
    import org.springframework.stereotype.Component;

    import javax.crypto.SecretKey;
    import java.nio.charset.StandardCharsets;
    import java.util.*;

    @Component
    public class SecurityService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final SecretKey key;
        private final ClientBlockService clientBlockService;
        private final Integer expirationInSeconds;
        private final String issuer;

        public SecurityService(
                UserRepository userRepository,
                PasswordEncoder passwordEncoder,
                ClientBlockService clientBlockService,
                @Value("${jwt.secret}") String secret,
                @Value("${jwt.expiration}") Integer expirationInSeconds,
                @Value("${jwt.issuer}") String issuer) {
            this.userRepository = userRepository;
            this.passwordEncoder = passwordEncoder;
            this.clientBlockService = clientBlockService;
            this.expirationInSeconds = expirationInSeconds;
            this.issuer = issuer;

            byte[] keyBytes = Base64.getEncoder().encode(secret.getBytes(StandardCharsets.UTF_8));
            this.key = Keys.hmacShaKeyFor(keyBytes);
        }

        private TokenDetails generateToken(User user) {
            Map<String, Object> claims = new HashMap<>();
            claims.put("ROLE", user.getRole() != null ? user.getRole().toString() : "");
            claims.put("name", user.getName());
            return generateToken(claims, user.getEmail());
        }

        private TokenDetails generateToken(Map<String, Object> claims, String subject) {
            long expirationTimeInMilliseconds = expirationInSeconds * 1000L;
            Date expirationDate = new Date(System.currentTimeMillis() + expirationTimeInMilliseconds);
            return generateToken(expirationDate, claims, subject);
        }

        private TokenDetails generateToken(Date expirationDate, Map<String, Object> claims, String subject) {
            Date createdDate = new Date();

            String token = Jwts.builder()
                    .claims(claims)
                    .subject(subject)
                    .issuer(issuer)
                    .issuedAt(createdDate)
                    .expiration(expirationDate)
                    .id(UUID.randomUUID().toString())
                    .signWith(key, Jwts.SIG.HS256)
                    .compact();

            return TokenDetails.builder()
                    .token(token)
                    .userEmail(subject)
                    .issuedAt(createdDate)
                    .expiresAt(expirationDate)
                    .build();
        }

        public Optional<TokenDetails> authenticate(String email, String password) {
            User user = userRepository.findUserByEmail(email)
                    .orElseThrow(() -> new AuthException("There's no user with this email", "CODE_INVALID_EMAIL"));

            if (!passwordEncoder.matches(password, user.getPassword())) {
                throw new AuthException("Invalid password", "CODE_INVALID_PASSWORD");
            }

            if (clientBlockService.isBlocked(email)) {
                throw new AuthException("Your account is blocked", "CODE_ACCOUNT_BLOCKED");
            }

            return Optional.of(generateToken(user));
        }
    }