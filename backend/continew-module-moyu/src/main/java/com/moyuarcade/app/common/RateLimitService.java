package com.moyuarcade.app.common;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RateLimitService {
    private final MoyuCacheStore cacheStore;

    public RateLimitService(MoyuCacheStore cacheStore) {
        this.cacheStore = cacheStore;
    }

    public void checkLimit(HttpServletRequest req, String routeKey, int maxRequests, Duration window) {
        String ip = resolveClientIp(req);
        String key = MoyuCacheStore.KEY_RL_PREFIX + ip + ":" + routeKey;
        long count = cacheStore.incrementWithTtl(key, window);
        if (count > maxRequests) {
            throw new BusinessException(429, "操作过于频繁，请稍后再试");
        }
    }

    public String resolveClientIp(HttpServletRequest req) {
        if (req == null) return "unknown";
        String realIp = req.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        String forwarded = req.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            int comma = forwarded.indexOf(',');
            return (comma > 0 ? forwarded.substring(0, comma) : forwarded).trim();
        }
        String remote = req.getRemoteAddr();
        return remote != null && !remote.isBlank() ? remote : "unknown";
    }
}
