package com.moyuarcade.app.config;

import com.moyuarcade.app.common.InMemoryMoyuCacheStore;
import com.moyuarcade.app.common.MoyuCacheStore;
import com.moyuarcade.app.common.RedisMoyuCacheStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class MoyuCacheConfig {

    @Bean
    @ConditionalOnProperty(name = "moyu.cache.type", havingValue = "redis")
    public MoyuCacheStore redisMoyuCacheStore(StringRedisTemplate redisTemplate) {
        return new RedisMoyuCacheStore(redisTemplate);
    }

    @Bean
    @ConditionalOnMissingBean(MoyuCacheStore.class)
    public MoyuCacheStore inMemoryMoyuCacheStore() {
        return new InMemoryMoyuCacheStore();
    }
}
