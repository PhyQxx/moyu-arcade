package com.moyuarcade.app.auth;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.moyuarcade.app.auth.AuthDtos.AuthTokenView;
import com.moyuarcade.app.auth.AuthDtos.LoginRequest;
import com.moyuarcade.app.auth.AuthDtos.RegisterRequest;
import com.moyuarcade.app.auth.AuthDtos.UserProfileView;
import com.moyuarcade.app.common.BusinessException;
import com.moyuarcade.app.common.SanitizeUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
public class AuthService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthTokenView register(RegisterRequest req) {
        String username = req.username().trim();
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, username));
        if (exists != null && exists > 0) {
            throw new BusinessException(409, "用户名已被注册");
        }
        String cleanNick = req.nickname() == null ? "" : SanitizeUtils.stripHtmlTags(req.nickname().trim());
        UserEntity entity = new UserEntity();
        entity.setUsername(username);
        entity.setPasswordHash(passwordEncoder.encode(req.password()));
        entity.setNickname(cleanNick.isEmpty() ? username : cleanNick);
        entity.setRole("USER");
        entity.setCreatedAt(OffsetDateTime.now());
        userMapper.insert(entity);

        return issueToken(entity);
    }

    public AuthTokenView login(LoginRequest req) {
        String username = req.username().trim();
        UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, username));
        if (user == null || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        return issueToken(user);
    }

    public void logout() {
        StpUtil.logout();
    }

    public UserProfileView currentUser() {
        long userId = StpUtil.getLoginIdAsLong();
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            StpUtil.logout();
            throw new BusinessException(401, "账号不存在或已失效");
        }
        return toProfile(user);
    }

    private AuthTokenView issueToken(UserEntity user) {
        StpUtil.login(user.getId());
        SaTokenInfo info = StpUtil.getTokenInfo();
        return new AuthTokenView(info.getTokenName(), info.getTokenValue(), toProfile(user));
    }

    private UserProfileView toProfile(UserEntity u) {
        String nick = u.getNickname() != null && !u.getNickname().isBlank() ? u.getNickname() : u.getUsername();
        return new UserProfileView(u.getId(), u.getUsername(), nick, u.getRole());
    }
}
