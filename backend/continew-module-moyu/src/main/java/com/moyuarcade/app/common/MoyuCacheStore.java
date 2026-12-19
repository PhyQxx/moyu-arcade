package com.moyuarcade.app.common;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * 缓存与统计抽象（严格对应 TECH_DESIGN.md 5.1 节 Redis Key 规范）。
 */
public interface MoyuCacheStore {
    String KEY_CATALOG_PUBLISHED = "moyu:catalog:published";
    String KEY_PLAY_DELTA = "moyu:stats:play:delta";
    String KEY_RANK_HOT = "moyu:rank:hot";
    String KEY_RL_PREFIX = "moyu:rl:";
    String KEY_LIKE_PREFIX = "moyu:like:";

    String get(String key);

    void set(String key, String value, Duration ttl);

    void delete(String key);

    long incrementWithTtl(String key, Duration ttl);

    boolean setIfAbsent(String key, String value, Duration ttl);

    long hashIncrement(String key, String field, long delta);

    Map<String, Long> drainHash(String key);

    Map<String, Long> getHash(String key);

    void zSetReplace(String key, Map<String, Double> scores, Duration ttl);

    void zSetIncrement(String key, String member, double delta);

    List<String> zSetTopMembers(String key, int limit);
}
