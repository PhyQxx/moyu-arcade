package com.moyuarcade.app.common;

import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RedisMoyuCacheStore implements MoyuCacheStore {
    private final StringRedisTemplate redisTemplate;

    public RedisMoyuCacheStore(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public String get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public void set(String key, String value, Duration ttl) {
        redisTemplate.opsForValue().set(key, value, ttl);
    }

    @Override
    public void delete(String key) {
        redisTemplate.delete(key);
    }

    @Override
    public long incrementWithTtl(String key, Duration ttl) {
        Long val = redisTemplate.opsForValue().increment(key);
        if (val != null && val == 1L) {
            redisTemplate.expire(key, ttl);
        }
        return val != null ? val : 1L;
    }

    @Override
    public boolean setIfAbsent(String key, String value, Duration ttl) {
        Boolean ok = redisTemplate.opsForValue().setIfAbsent(key, value, ttl);
        return Boolean.TRUE.equals(ok);
    }

    @Override
    public long hashIncrement(String key, String field, long delta) {
        Long val = redisTemplate.opsForHash().increment(key, field, delta);
        return val != null ? val : delta;
    }

    @Override
    public Map<String, Long> drainHash(String key) {
        Map<String, Long> result = getHash(key);
        if (!result.isEmpty()) {
            redisTemplate.delete(key);
        }
        return result;
    }

    @Override
    public Map<String, Long> getHash(String key) {
        HashOperations<String, Object, Object> ops = redisTemplate.opsForHash();
        Map<Object, Object> entries = ops.entries(key);
        Map<String, Long> result = new HashMap<>();
        if (entries == null) return result;
        for (Map.Entry<Object, Object> entry : entries.entrySet()) {
            try {
                result.put(entry.getKey().toString(), Long.parseLong(entry.getValue().toString()));
            } catch (NumberFormatException ignored) {
                // ignore malformed entry
            }
        }
        return result;
    }

    @Override
    public void zSetReplace(String key, Map<String, Double> scores, Duration ttl) {
        ZSetOperations<String, String> ops = redisTemplate.opsForZSet();
        redisTemplate.delete(key);
        if (scores.isEmpty()) return;
        for (Map.Entry<String, Double> entry : scores.entrySet()) {
            ops.add(key, entry.getKey(), entry.getValue());
        }
        redisTemplate.expire(key, ttl);
    }

    @Override
    public void zSetIncrement(String key, String member, double delta) {
        redisTemplate.opsForZSet().incrementScore(key, member, delta);
    }

    @Override
    public List<String> zSetTopMembers(String key, int limit) {
        Set<String> set = redisTemplate.opsForZSet().reverseRange(key, 0, Math.max(0, limit - 1));
        if (set == null) return List.of();
        return new ArrayList<>(set);
    }
}
