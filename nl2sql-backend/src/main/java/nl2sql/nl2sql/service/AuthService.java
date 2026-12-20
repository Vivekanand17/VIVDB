package nl2sql.nl2sql.service;

import nl2sql.nl2sql.dto.auth.*;
import nl2sql.nl2sql.model.AppUser;
import nl2sql.nl2sql.model.RefreshToken;
import nl2sql.nl2sql.repository.AppUserRepository;
import nl2sql.nl2sql.repository.RefreshTokenRepository;
import nl2sql.nl2sql.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

@Service
public class AuthService {
    private final AppUserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final SecureRandom random = new SecureRandom();
    private final long refreshTokenDays;

    public AuthService(AppUserRepository users, RefreshTokenRepository refreshTokens,
                       PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       @Value("${app.security.refresh-token-days:30}") long refreshTokenDays) {
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenDays = refreshTokenDays;
    }

    @Transactional
    public AuthResult register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (users.existsByEmailIgnoreCase(email)) throw new IllegalArgumentException("Email is already registered");
        AppUser user = new AppUser();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        AppUser saved = users.save(user);
        return issueTokens(saved);
    }

    @Transactional
    public AuthResult login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        return issueTokens(users.findByEmailIgnoreCase(email).orElseThrow());
    }

    @Transactional
    public AuthResult refresh(String rawToken) {
        RefreshToken current = findValid(rawToken);
        current.setRevokedAt(Instant.now());
        refreshTokens.save(current);
        return issueTokens(current.getUser());
    }

    @Transactional
    public void revoke(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) return;
        refreshTokens.findByTokenHash(hash(rawToken)).ifPresent(token -> {
            token.setRevokedAt(Instant.now());
            refreshTokens.save(token);
        });
    }

    public ResponseCookie refreshCookie(String rawToken) {
        return ResponseCookie.from("vivdb_refresh", rawToken)
                .httpOnly(true).secure(false).sameSite("Lax")
                .path("/api/auth").maxAge(Duration.ofDays(refreshTokenDays)).build();
    }

    public ResponseCookie clearRefreshCookie() {
        return ResponseCookie.from("vivdb_refresh", "")
                .httpOnly(true).secure(false).sameSite("Lax")
                .path("/api/auth").maxAge(Duration.ZERO).build();
    }

    private AuthResult issueTokens(AppUser user) {
        byte[] bytes = new byte[48];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setTokenHash(hash(raw));
        token.setExpiresAt(Instant.now().plus(Duration.ofDays(refreshTokenDays)));
        refreshTokens.save(token);
        return new AuthResult(jwtService.createAccessToken(user), UserResponse.from(user), raw);
    }

    private RefreshToken findValid(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) throw new IllegalArgumentException("Refresh token is missing");
        RefreshToken token = refreshTokens.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new IllegalArgumentException("Refresh token is invalid"));
        if (token.getRevokedAt() != null || token.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Refresh token is expired or revoked");
        }
        return token;
    }

    private String normalizeEmail(String email) { return email.trim().toLowerCase(); }

    private String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte b : digest) result.append(String.format("%02x", b));
            return result.toString();
        } catch (Exception ex) { throw new IllegalStateException("Unable to hash refresh token", ex); }
    }

    public record AuthResult(String accessToken, UserResponse user, String refreshToken) {}
}
