package com.moyuarcade.app.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.moyuarcade.app.common.SanitizeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
public class AdminBootstrapRunner implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;
    private final String adminNickname;

    public AdminBootstrapRunner(
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            @Value("${moyu.admin.username:}") String adminUsername,
            @Value("${moyu.admin.password:}") String adminPassword,
            @Value("${moyu.admin.nickname:站长管理员}") String adminNickname) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
        this.adminNickname = adminNickname;
    }

    @Override
    public void run(ApplicationArguments args) {
        String username = adminUsername == null ? "" : adminUsername.trim();
        if (username.isEmpty() || adminPassword == null || adminPassword.isBlank()) {
            log.info("未配置 MOYU_ADMIN_USERNAME / MOYU_ADMIN_PASSWORD，跳过默认管理员初始化");
            return;
        }
        Long exists = userMapper.selectCount(
                new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, username));
        if (exists != null && exists > 0) {
            return;
        }
        String cleanNick = adminNickname == null ? "" : SanitizeUtils.stripHtmlTags(adminNickname.trim());
        UserEntity admin = new UserEntity();
        admin.setUsername(username);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setNickname(cleanNick.isEmpty() ? username : cleanNick);
        admin.setRole("ADMIN");
        admin.setCreatedAt(OffsetDateTime.now());
        userMapper.insert(admin);
        log.info("已通过环境变量初始化管理员账号: {}", username);
    }
}
