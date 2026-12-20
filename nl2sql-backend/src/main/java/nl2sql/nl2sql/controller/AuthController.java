package nl2sql.nl2sql.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import nl2sql.nl2sql.dto.auth.*;
import nl2sql.nl2sql.service.AuthService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return withRefreshCookie(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return withRefreshCookie(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(HttpServletRequest request) {
        return withRefreshCookie(authService.refresh(refreshCookieValue(request)));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        authService.revoke(refreshCookieValue(request));
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, authService.clearRefreshCookie().toString()).build();
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return ((nl2sql.nl2sql.security.AppUserDetails) authentication.getPrincipal()).getUser() == null
                ? null
                : UserResponse.from(((nl2sql.nl2sql.security.AppUserDetails) authentication.getPrincipal()).getUser());
    }

    private ResponseEntity<AuthResponse> withRefreshCookie(AuthService.AuthResult result) {
        ResponseCookie cookie = authService.refreshCookie(result.refreshToken());
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new AuthResponse(result.accessToken(), result.user()));
    }

    private String refreshCookieValue(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        for (Cookie cookie : request.getCookies()) {
            if ("vivdb_refresh".equals(cookie.getName())) return cookie.getValue();
        }
        return null;
    }
}
