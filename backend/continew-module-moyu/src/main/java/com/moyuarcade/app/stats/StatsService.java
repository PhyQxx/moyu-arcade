package com.moyuarcade.app.stats;

import com.moyuarcade.app.catalog.GameEntity;
import com.moyuarcade.app.catalog.GameMapper;
import com.moyuarcade.app.catalog.GameService;
import com.moyuarcade.app.common.BusinessException;
import com.moyuarcade.app.common.MoyuCacheStore;
import com.moyuarcade.app.member.MemberService;
import com.moyuarcade.app.stats.StatsDtos.FlushResult;
import com.moyuarcade.app.stats.StatsDtos.LikeResult;
import com.moyuarcade.app.stats.StatsDtos.PlayResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;

@Service
public class StatsService {
    private final GameMapper gameMapper;
    private final GameService gameService;
    private final MemberService memberService;
    private final MoyuCacheStore cacheStore;

    public StatsService(GameMapper gameMapper, GameService gameService,
                        MemberService memberService, MoyuCacheStore cacheStore) {
        this.gameMapper = gameMapper;
        this.gameService = gameService;
        this.memberService = memberService;
        this.cacheStore = cacheStore;
    }

    public PlayResult recordPlay(String slug, Long optionalUserId) {
        GameEntity game = requirePublished(slug);
        long delta = cacheStore.hashIncrement(MoyuCacheStore.KEY_PLAY_DELTA, slug, 1L);
        cacheStore.zSetIncrement(MoyuCacheStore.KEY_RANK_HOT, slug, 1.0);
        if (optionalUserId != null) {
            memberService.recordRecent(optionalUserId, slug);
        }
        long base = game.getPlayCount() != null ? game.getPlayCount() : 0L;
        return new PlayResult(slug, base + delta);
    }

    public LikeResult recordLike(String slug, String clientIdentity) {
        GameEntity game = requirePublished(slug);
        String key = MoyuCacheStore.KEY_LIKE_PREFIX + slug + ":" + clientIdentity;
        boolean firstTime = cacheStore.setIfAbsent(key, "1", Duration.ofHours(24));
        int base = game.getLikeCount() != null ? game.getLikeCount() : 0;
        if (firstTime) {
            gameMapper.incrementLikeCount(slug);
            cacheStore.delete(MoyuCacheStore.KEY_CATALOG_PUBLISHED);
            return new LikeResult(slug, base + 1, true);
        }
        return new LikeResult(slug, base, false);
    }

    @Scheduled(fixedDelayString = "${moyu.stats.flush-interval-ms:300000}")
    public FlushResult flushPlayDeltas() {
        Map<String, Long> pending = cacheStore.drainHash(MoyuCacheStore.KEY_PLAY_DELTA);
        if (pending.isEmpty()) {
            return new FlushResult(0, 0L);
        }
        int games = 0;
        long total = 0L;
        for (Map.Entry<String, Long> entry : pending.entrySet()) {
            long d = entry.getValue() != null ? entry.getValue() : 0L;
            if (d <= 0L) continue;
            if (gameMapper.addPlayCount(entry.getKey(), d) > 0) {
                games++;
                total += d;
            }
        }
        if (games > 0) {
            gameService.evictCatalogCache();
        }
        return new FlushResult(games, total);
    }

    private GameEntity requirePublished(String slug) {
        GameEntity game = gameService.findBySlug(slug);
        if (game == null || !"published".equals(game.getStatus())) {
            throw new BusinessException(404, "游戏不存在或暂未上线");
        }
        return game;
    }
}
