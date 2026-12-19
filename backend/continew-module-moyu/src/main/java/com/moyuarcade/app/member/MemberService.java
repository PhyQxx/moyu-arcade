package com.moyuarcade.app.member;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.moyuarcade.app.catalog.GameEntity;
import com.moyuarcade.app.catalog.GameMapper;
import com.moyuarcade.app.common.BusinessException;
import com.moyuarcade.app.member.MemberDtos.MemberStateView;
import com.moyuarcade.app.member.MemberDtos.MemberSyncRequest;
import com.moyuarcade.app.member.MemberDtos.RecentPlayItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class MemberService {
    private static final int MAX_RECENT = 8;

    private final UserFavoriteMapper favMapper;
    private final PlayHistoryMapper historyMapper;
    private final GameMapper gameMapper;

    public MemberService(UserFavoriteMapper favMapper, PlayHistoryMapper historyMapper, GameMapper gameMapper) {
        this.favMapper = favMapper;
        this.historyMapper = historyMapper;
        this.gameMapper = gameMapper;
    }

    public List<String> listFavorites(Long userId) {
        List<UserFavoriteEntity> rows = favMapper.selectList(
                new LambdaQueryWrapper<UserFavoriteEntity>()
                        .eq(UserFavoriteEntity::getUserId, userId)
                        .orderByDesc(UserFavoriteEntity::getCreatedAt)
        );
        if (rows.isEmpty()) return List.of();
        Map<Long, String> slugMap = publishedSlugById();
        return rows.stream()
                .map(r -> slugMap.get(r.getGameId()))
                .filter(Objects::nonNull)
                .toList();
    }

    @Transactional
    public void addFavorite(Long userId, String slug) {
        GameEntity game = requirePublishedGame(slug);
        upsertFavorite(userId, game.getId());
    }

    @Transactional
    public void removeFavorite(Long userId, String slug) {
        GameEntity game = findBySlug(slug);
        if (game == null) return;
        favMapper.delete(new LambdaQueryWrapper<UserFavoriteEntity>()
                .eq(UserFavoriteEntity::getUserId, userId)
                .eq(UserFavoriteEntity::getGameId, game.getId()));
    }

    public List<RecentPlayItem> listRecent(Long userId) {
        List<PlayHistoryEntity> rows = historyMapper.selectList(
                new LambdaQueryWrapper<PlayHistoryEntity>()
                        .eq(PlayHistoryEntity::getUserId, userId)
                        .orderByDesc(PlayHistoryEntity::getLastPlayedAt)
        );
        if (rows.isEmpty()) return List.of();
        Map<Long, String> slugMap = publishedSlugById();
        return rows.stream()
                .filter(r -> slugMap.containsKey(r.getGameId()))
                .limit(MAX_RECENT)
                .map(r -> new RecentPlayItem(
                        slugMap.get(r.getGameId()),
                        r.getLastPlayedAt() != null ? r.getLastPlayedAt().toInstant().toEpochMilli() : 0L))
                .toList();
    }

    @Transactional
    public void recordRecent(Long userId, String slug) {
        recordRecentAt(userId, slug, OffsetDateTime.now(ZoneOffset.UTC));
    }

    @Transactional
    public void recordRecentAt(Long userId, String slug, OffsetDateTime playedAt) {
        GameEntity game = findBySlug(slug);
        if (game == null || !"published".equals(game.getStatus())) return;
        upsertHistory(userId, game.getId(), playedAt);
        trimHistory(userId);
    }

    @Transactional
    public void clearRecent(Long userId) {
        historyMapper.delete(new LambdaQueryWrapper<PlayHistoryEntity>()
                .eq(PlayHistoryEntity::getUserId, userId));
    }

    @Transactional
    public MemberStateView syncGuestData(Long userId, MemberSyncRequest req) {
        if (req != null && req.favorites() != null) {
            for (String slug : req.favorites()) {
                if (slug == null || slug.isBlank()) continue;
                GameEntity game = findBySlug(slug.trim());
                if (game != null && "published".equals(game.getStatus())) {
                    upsertFavorite(userId, game.getId());
                }
            }
        }
        if (req != null && req.recent() != null) {
            List<RecentPlayItem> sorted = req.recent().stream()
                    .filter(i -> i != null && i.slug() != null && !i.slug().isBlank())
                    .sorted(Comparator.comparingLong(RecentPlayItem::ts).reversed())
                    .toList();
            for (RecentPlayItem item : sorted) {
                GameEntity game = findBySlug(item.slug().trim());
                if (game == null || !"published".equals(game.getStatus())) continue;
                OffsetDateTime ts = item.ts() > 0
                        ? OffsetDateTime.ofInstant(Instant.ofEpochMilli(item.ts()), ZoneOffset.UTC)
                        : OffsetDateTime.now(ZoneOffset.UTC);
                upsertHistory(userId, game.getId(), ts);
            }
            trimHistory(userId);
        }
        return new MemberStateView(listFavorites(userId), listRecent(userId));
    }

    private void upsertFavorite(Long userId, Long gameId) {
        Long count = favMapper.selectCount(new LambdaQueryWrapper<UserFavoriteEntity>()
                .eq(UserFavoriteEntity::getUserId, userId)
                .eq(UserFavoriteEntity::getGameId, gameId));
        if (count != null && count > 0) return;
        UserFavoriteEntity entity = new UserFavoriteEntity();
        entity.setUserId(userId);
        entity.setGameId(gameId);
        entity.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        favMapper.insert(entity);
    }

    private void upsertHistory(Long userId, Long gameId, OffsetDateTime incomingTime) {
        LambdaQueryWrapper<PlayHistoryEntity> wrapper = new LambdaQueryWrapper<PlayHistoryEntity>()
                .eq(PlayHistoryEntity::getUserId, userId)
                .eq(PlayHistoryEntity::getGameId, gameId);
        PlayHistoryEntity existing = historyMapper.selectOne(wrapper);
        if (existing != null && existing.getLastPlayedAt() != null && !incomingTime.isAfter(existing.getLastPlayedAt())) {
            return;
        }
        if (existing != null) {
            historyMapper.delete(wrapper);
        }
        PlayHistoryEntity next = new PlayHistoryEntity();
        next.setUserId(userId);
        next.setGameId(gameId);
        next.setLastPlayedAt(incomingTime);
        historyMapper.insert(next);
    }

    private void trimHistory(Long userId) {
        List<PlayHistoryEntity> all = historyMapper.selectList(
                new LambdaQueryWrapper<PlayHistoryEntity>()
                        .eq(PlayHistoryEntity::getUserId, userId)
                        .orderByDesc(PlayHistoryEntity::getLastPlayedAt)
        );
        for (int i = MAX_RECENT; i < all.size(); i++) {
            PlayHistoryEntity old = all.get(i);
            historyMapper.delete(new LambdaQueryWrapper<PlayHistoryEntity>()
                    .eq(PlayHistoryEntity::getUserId, userId)
                    .eq(PlayHistoryEntity::getGameId, old.getGameId()));
        }
    }

    private GameEntity findBySlug(String slug) {
        return gameMapper.selectOne(new LambdaQueryWrapper<GameEntity>().eq(GameEntity::getSlug, slug));
    }

    private GameEntity requirePublishedGame(String slug) {
        GameEntity game = findBySlug(slug);
        if (game == null || !"published".equals(game.getStatus())) {
            throw new BusinessException(404, "游戏不存在或暂未上线");
        }
        return game;
    }

    private Map<Long, String> publishedSlugById() {
        Map<Long, String> map = new HashMap<>();
        for (GameEntity g : gameMapper.selectList(new LambdaQueryWrapper<GameEntity>().eq(GameEntity::getStatus, "published"))) {
            map.put(g.getId(), g.getSlug());
        }
        return map;
    }
}
