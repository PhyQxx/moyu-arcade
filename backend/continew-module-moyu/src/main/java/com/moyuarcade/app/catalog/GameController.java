package com.moyuarcade.app.catalog;

import cn.dev33.satoken.stp.StpUtil;
import com.moyuarcade.app.catalog.GameDtos.GameView;
import com.moyuarcade.app.common.ApiResponse;
import com.moyuarcade.app.common.RateLimitService;
import com.moyuarcade.app.stats.StatsDtos.LikeResult;
import com.moyuarcade.app.stats.StatsDtos.PlayResult;
import com.moyuarcade.app.stats.StatsService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/api/v1/games")
public class GameController {
    private static final Duration LIMIT_WIN = Duration.ofSeconds(60);

    private final GameService gameService;
    private final StatsService statsService;
    private final RateLimitService rateLimit;

    public GameController(GameService gameService, StatsService statsService, RateLimitService rateLimit) {
        this.gameService = gameService;
        this.statsService = statsService;
        this.rateLimit = rateLimit;
    }

    @GetMapping
    public ApiResponse<List<GameView>> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean mobileReady,
            @RequestParam(required = false) String licenseStatus,
            @RequestParam(required = false) String sort) {
        return ApiResponse.ok(gameService.listPublished(category, q, mobileReady, licenseStatus, sort));
    }

    @GetMapping("/{slug}")
    public ApiResponse<GameView> detail(@PathVariable String slug) {
        return ApiResponse.ok(gameService.getPublishedBySlug(slug));
    }

    @PostMapping("/{slug}/play")
    public ApiResponse<PlayResult> play(@PathVariable String slug, HttpServletRequest req) {
        rateLimit.checkLimit(req, "game-play", 60, LIMIT_WIN);
        Long uid = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
        return ApiResponse.ok(statsService.recordPlay(slug, uid));
    }

    @PostMapping("/{slug}/like")
    public ApiResponse<LikeResult> like(@PathVariable String slug, HttpServletRequest req) {
        rateLimit.checkLimit(req, "game-like", 30, LIMIT_WIN);
        String who = StpUtil.isLogin() ? "u:" + StpUtil.getLoginIdAsLong() : "ip:" + rateLimit.resolveClientIp(req);
        return ApiResponse.ok(statsService.recordLike(slug, who));
    }
}
