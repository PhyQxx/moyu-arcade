package com.moyuarcade.app.catalog;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import com.moyuarcade.app.catalog.GameDtos.GameView;
import com.moyuarcade.app.catalog.GameDtos.UpsertGameRequest;
import com.moyuarcade.app.common.BusinessException;
import com.moyuarcade.app.common.MoyuCacheStore;
import com.moyuarcade.app.common.SanitizeUtils;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class GameService {
    private static final Duration CATALOG_TTL = Duration.ofMinutes(10);
    private static final TypeReference<List<GameView>> GAME_LIST_TYPE = new TypeReference<>() {};
    private static final TypeReference<List<String>> STRING_LIST_TYPE = new TypeReference<>() {};

    private final GameMapper gameMapper;
    private final MoyuCacheStore cacheStore;
    private final ObjectMapper objectMapper;

    public GameService(GameMapper gameMapper, MoyuCacheStore cacheStore, ObjectMapper objectMapper) {
        this.gameMapper = gameMapper;
        this.cacheStore = cacheStore;
        this.objectMapper = objectMapper;
    }

    public List<GameView> listPublished(String category, String q, Boolean mobileReady, String licenseStatus, String sort) {
        List<GameView> base = loadPublishedCached();
        Map<String, Long> deltaMap = cacheStore.getHash(MoyuCacheStore.KEY_PLAY_DELTA);
        String kw = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);

        List<GameView> filtered = base.stream()
                .map(g -> applyDelta(g, deltaMap.getOrDefault(g.slug(), 0L)))
                .filter(g -> category == null || category.isBlank() || "全部".equals(category) || category.equals(g.category()))
                .filter(g -> mobileReady == null || !mobileReady || g.mobileReady())
                .filter(g -> licenseStatus == null || licenseStatus.isBlank() || licenseStatus.equals(g.licenseStatus()))
                .filter(g -> matchesQuery(g, kw))
                .toList();

        if ("hot".equalsIgnoreCase(sort)) {
            return filtered.stream()
                    .sorted(Comparator.comparingLong(GameView::playCount).reversed()
                            .thenComparingInt(GameView::sortOrder))
                    .toList();
        }
        return filtered.stream()
                .sorted(Comparator.comparingInt(GameView::sortOrder))
                .toList();
    }

    public GameView getPublishedBySlug(String slug) {
        GameEntity entity = findBySlug(slug);
        if (entity == null || !"published".equals(entity.getStatus())) {
            throw new BusinessException(404, "游戏不存在或暂未公开上线");
        }
        Map<String, Long> deltaMap = cacheStore.getHash(MoyuCacheStore.KEY_PLAY_DELTA);
        return applyDelta(toView(entity), deltaMap.getOrDefault(slug, 0L));
    }

    public GameEntity findBySlug(String slug) {
        return gameMapper.selectOne(new LambdaQueryWrapper<GameEntity>().eq(GameEntity::getSlug, slug));
    }

    public List<GameView> listAllForAdmin() {
        Map<String, Long> deltaMap = cacheStore.getHash(MoyuCacheStore.KEY_PLAY_DELTA);
        return gameMapper.selectList(new LambdaQueryWrapper<GameEntity>().orderByAsc(GameEntity::getSortOrder, GameEntity::getId))
                .stream()
                .map(e -> applyDelta(toView(e), deltaMap.getOrDefault(e.getSlug(), 0L)))
                .toList();
    }

    public GameView createGame(UpsertGameRequest req) {
        if (!SanitizeUtils.isValidHttpsUrl(req.sourceUrl())) {
            throw new BusinessException(400, "上游仓库地址必须为合法的 https:// 链接");
        }
        if (findBySlug(req.slug()) != null) {
            throw new BusinessException(409, "slug 已存在: " + req.slug());
        }
        GameEntity entity = new GameEntity();
        applyRequest(entity, req);
        entity.setPlayCount(0L);
        entity.setLikeCount(0);
        entity.setRepoStars(0);
        entity.setCreatedAt(OffsetDateTime.now());
        entity.setUpdatedAt(OffsetDateTime.now());
        gameMapper.insert(entity);
        evictCatalogCache();
        return toView(entity);
    }

    public GameView updateGame(Long id, UpsertGameRequest req) {
        if (!SanitizeUtils.isValidHttpsUrl(req.sourceUrl())) {
            throw new BusinessException(400, "上游仓库地址必须为合法的 https:// 链接");
        }
        GameEntity entity = gameMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(404, "游戏不存在");
        }
        applyRequest(entity, req);
        entity.setUpdatedAt(OffsetDateTime.now());
        gameMapper.updateById(entity);
        evictCatalogCache();
        return toView(entity);
    }

    public GameView updateStatus(Long id, String status) {
        GameEntity entity = gameMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(404, "游戏不存在");
        }
        entity.setStatus(status);
        entity.setUpdatedAt(OffsetDateTime.now());
        gameMapper.updateById(entity);
        evictCatalogCache();
        return toView(entity);
    }

    public void deleteGame(Long id) {
        if (gameMapper.deleteById(id) == 0) {
            throw new BusinessException(404, "游戏不存在");
        }
        evictCatalogCache();
    }

    public void evictCatalogCache() {
        cacheStore.delete(MoyuCacheStore.KEY_CATALOG_PUBLISHED);
        refreshHotRankCache();
    }

    public void refreshHotRankCache() {
        List<GameEntity> published = gameMapper.selectList(
                new LambdaQueryWrapper<GameEntity>().eq(GameEntity::getStatus, "published")
        );
        Map<String, Long> deltaMap = cacheStore.getHash(MoyuCacheStore.KEY_PLAY_DELTA);
        Map<String, Double> scores = new HashMap<>();
        for (GameEntity g : published) {
            long total = (g.getPlayCount() != null ? g.getPlayCount() : 0L) + deltaMap.getOrDefault(g.getSlug(), 0L);
            scores.put(g.getSlug(), (double) total);
        }
        cacheStore.zSetReplace(MoyuCacheStore.KEY_RANK_HOT, scores, CATALOG_TTL);
    }

    public List<GameView> loadPublishedCached() {
        String cached = cacheStore.get(MoyuCacheStore.KEY_CATALOG_PUBLISHED);
        if (cached != null && !cached.isBlank()) {
            try {
                return objectMapper.readValue(cached, GAME_LIST_TYPE);
            } catch (Exception ignored) {
                // rebuild cache on parse error
            }
        }
        List<GameView> list = gameMapper.selectList(
                        new LambdaQueryWrapper<GameEntity>()
                                .eq(GameEntity::getStatus, "published")
                                .orderByAsc(GameEntity::getSortOrder, GameEntity::getId)
                ).stream()
                .map(this::toView)
                .toList();
        try {
            cacheStore.set(MoyuCacheStore.KEY_CATALOG_PUBLISHED, objectMapper.writeValueAsString(list), CATALOG_TTL);
        } catch (Exception ignored) {
            // non-fatal cache write failure
        }
        return list;
    }

    public GameView toView(GameEntity e) {
        return new GameView(
                e.getId(),
                e.getSlug(),
                e.getName(),
                e.getCategory(),
                parseTags(e.getTags()),
                e.getDescription() != null ? e.getDescription() : "",
                e.getEntryUrl(),
                e.getCoverUrl(),
                e.getOrientation() != null ? e.getOrientation() : "any",
                Boolean.TRUE.equals(e.getMobileReady()),
                e.getPlayersMode() != null ? e.getPlayersMode() : "单人",
                e.getAuthor() != null ? e.getAuthor() : "",
                e.getSourceUrl(),
                e.getLicense() != null ? e.getLicense() : "待确认",
                e.getLicenseStatus() != null ? e.getLicenseStatus() : "pending",
                e.getRepoStars() != null ? e.getRepoStars() : 0,
                e.getRepoUpdatedAt(),
                e.getPlayCount() != null ? e.getPlayCount() : 0L,
                e.getLikeCount() != null ? e.getLikeCount() : 0,
                e.getStatus() != null ? e.getStatus() : "draft",
                e.getSortOrder() != null ? e.getSortOrder() : 100
        );
    }

    private void applyRequest(GameEntity e, UpsertGameRequest req) {
        e.setSlug(req.slug().trim());
        e.setName(SanitizeUtils.stripHtmlTags(req.name().trim()));
        e.setCategory(SanitizeUtils.stripHtmlTags(req.category().trim()));
        try {
            e.setTags(objectMapper.writeValueAsString(req.tags() != null ? req.tags() : List.of()));
        } catch (Exception ex) {
            e.setTags("[]");
        }
        e.setDescription(SanitizeUtils.stripHtmlTags(req.description() != null ? req.description().trim() : ""));
        e.setEntryUrl(req.entryUrl() != null && !req.entryUrl().isBlank()
                ? req.entryUrl().trim()
                : "/play/" + req.slug().trim() + "/index.html");
        e.setCoverUrl(req.coverUrl());
        e.setOrientation(req.orientation() != null ? req.orientation() : "any");
        e.setMobileReady(req.mobileReady() != null ? req.mobileReady() : Boolean.TRUE);
        e.setPlayersMode(req.playersMode() != null ? req.playersMode() : "单人");
        e.setAuthor(SanitizeUtils.stripHtmlTags(req.author() != null ? req.author().trim() : ""));
        e.setSourceUrl(req.sourceUrl().trim());
        e.setLicense(SanitizeUtils.stripHtmlTags(req.license() != null ? req.license().trim() : "待确认"));
        e.setLicenseStatus(req.licenseStatus() != null ? req.licenseStatus() : "pending");
        e.setStatus(req.status() != null ? req.status() : "draft");
        e.setSortOrder(req.sortOrder() != null ? req.sortOrder() : 100);
    }

    private GameView applyDelta(GameView g, long delta) {
        if (delta == 0L) return g;
        return new GameView(
                g.id(), g.slug(), g.name(), g.category(), g.tags(), g.description(),
                g.entryUrl(), g.coverUrl(), g.orientation(), g.mobileReady(), g.playersMode(),
                g.author(), g.sourceUrl(), g.license(), g.licenseStatus(), g.repoStars(),
                g.repoUpdatedAt(), g.playCount() + delta, g.likeCount(), g.status(), g.sortOrder()
        );
    }

    private boolean matchesQuery(GameView g, String kw) {
        if (kw.isEmpty()) return true;
        String hay = (g.name() + " " + g.category() + " " + g.description() + " " + g.author() + " " + g.license() + " " + String.join(" ", g.tags()))
                .toLowerCase(Locale.ROOT);
        return hay.contains(kw);
    }

    private List<String> parseTags(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        try {
            return objectMapper.readValue(raw, STRING_LIST_TYPE);
        } catch (Exception e) {
            return List.of();
        }
    }
}
