package com.moyuarcade.app.common;

import java.time.Duration;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存兜底实现（用于单元测试或未启动 Redis 的场景）。
 */
public class InMemoryMoyuCacheStore implements MoyuCacheStore {
    private record Entry(String value, long expiresAt) {
        boolean isExpired() {
            return expiresAt > 0 && System.currentTimeMillis() > expiresAt;
        }
    }

    private final Map<String, Entry> strings = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> counters = new ConcurrentHashMap<>();
    private final Map<String, Long> counterExpiries = new ConcurrentHashMap<>();
    private final Map<String, Map<String, Long>> hashes = new ConcurrentHashMap<>();
    private final Map<String, Map<String, Double>> zsets = new ConcurrentHashMap<>();
    private final Map<String, Long> zsetExpiries = new ConcurrentHashMap<>();

    @Override
    public String get(String key) {
        Entry e = strings.get(key);
        if (e == null) return null;
        if (e.isExpired()) {
            strings.remove(key);
            return null;
        }
        return e.value();
    }

    @Override
    public void set(String key, String value, Duration ttl) {
        long expiresAt = ttl != null ? System.currentTimeMillis() + ttl.toMillis() : 0L;
        strings.put(key, new Entry(value, expiresAt));
    }

    @Override
    public void delete(String key) {
        strings.remove(key);
        counters.remove(key);
        counterExpiries.remove(key);
        hashes.remove(key);
        zsets.remove(key);
        zsetExpiries.remove(key);
    }

    @Override
    public synchronized long incrementWithTtl(String key, Duration ttl) {
        long now = System.currentTimeMillis();
        Long exp = counterExpiries.get(key);
        if (exp == null || now > exp) {
            counters.put(key, new AtomicLong(0));
            counterExpiries.put(key, now + ttl.toMillis());
        }
        return counters.get(key).incrementAndGet();
    }

    @Override
    public synchronized boolean setIfAbsent(String key, String value, Duration ttl) {
        if (get(key) != null) return false;
        set(key, value, ttl);
        return true;
    }

    @Override
    public synchronized long hashIncrement(String key, String field, long delta) {
        Map<String, Long> map = hashes.computeIfAbsent(key, k -> new ConcurrentHashMap<>());
        long next = map.getOrDefault(field, 0L) + delta;
        map.put(field, next);
        return next;
    }

    @Override
    public synchronized Map<String, Long> drainHash(String key) {
        Map<String, Long> removed = hashes.remove(key);
        return removed != null ? new HashMap<>(removed) : new HashMap<>();
    }

    @Override
    public synchronized Map<String, Long> getHash(String key) {
        Map<String, Long> map = hashes.get(key);
        return map != null ? new HashMap<>(map) : new HashMap<>();
    }

    @Override
    public synchronized void zSetReplace(String key, Map<String, Double> scores, Duration ttl) {
        zsets.put(key, new ConcurrentHashMap<>(scores));
        zsetExpiries.put(key, System.currentTimeMillis() + ttl.toMillis());
    }

    @Override
    public synchronized void zSetIncrement(String key, String member, double delta) {
        Map<String, Double> map = zsets.computeIfAbsent(key, k -> new ConcurrentHashMap<>());
        map.put(member, map.getOrDefault(member, 0.0) + delta);
    }

    @Override
    public synchronized List<String> zSetTopMembers(String key, int limit) {
        Long exp = zsetExpiries.get(key);
        if (exp != null && System.currentTimeMillis() > exp) {
            zsets.remove(key);
            zsetExpiries.remove(key);
            return List.of();
        }
        Map<String, Double> map = zsets.get(key);
        if (map == null || map.isEmpty()) return List.of();
        return map.entrySet().stream()
                .sorted(Comparator.<Map.Entry<String, Double>>comparingDouble(Map.Entry::getValue).reversed())
                .limit(Math.max(0, limit))
                .map(Map.Entry::getKey)
                .toList();
    }
}
