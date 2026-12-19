package com.moyuarcade.app.auth;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.moyuarcade.app.auth.AuthDtos.AuthTokenView;
import com.moyuarcade.app.auth.AuthDtos.LoginRequest;
import com.moyuarcade.app.auth.AuthDtos.RegisterRequest;
import com.moyuarcade.app.auth.AuthDtos.UserProfileView;
import com.moyuarcade.app.common.ApiResponse;
import com.moyuarcade.app.common.RateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private static final Duration WINDOW = Duration.ofSeconds(60);

    private final AuthService authService;
    private final RateLimitService rateLimitService;

    public AuthController(AuthService authService, RateLimitService rateLimitService) {
        this.authService = authService;
        this.rateLimitService = rateLimitService;
    }

    @PostMapping("/register")
    public ApiResponse<AuthTokenView> register(@Valid @RequestBody RegisterRequest req, HttpServletRequest httpReq) {
        rateLimitService.checkLimit(httpReq, "auth-register", 10, WINDOW);
        return ApiResponse.ok(authService.register(req));
    }

    @PostMapping("/login")
    public ApiResponse<AuthTokenView> login(@Valid @RequestBody LoginRequest req, HttpServletRequest httpReq) {
        rateLimitService.checkLimit(httpReq, "auth-login", 20, WINDOW);
        return ApiResponse.ok(authService.login(req));
    }

    @SaCheckLogin
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        authService.logout();
        return ApiResponse.ok();
    }

    @SaCheckLogin
    @GetMapping("/me")
    public ApiResponse<UserProfileView> me() {
        return ApiResponse.ok(authService.currentUser());
    }
}
