package com.moyuarcade.app.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank(message = "用户名不能为空")
            @Pattern(regexp = "^[a-zA-Z0-9_-]{3,32}$", message = "用户名需为 3-32 位字母、数字、下划线或短横线")
            String username,
            @NotBlank(message = "密码不能为空")
            @Size(min = 6, max = 64, message = "密码长度需在 6-64 位之间")
            String password,
            String nickname
    ) {}

    public record LoginRequest(
            @NotBlank(message = "用户名不能为空")
            String username,
            @NotBlank(message = "密码不能为空")
            String password
    ) {}

    public record UserProfileView(Long id, String username, String nickname, String role) {}

    public record AuthTokenView(String tokenName, String tokenValue, UserProfileView user) {}
}
