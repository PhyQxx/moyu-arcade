package com.moyuarcade.app.catalog;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.moyuarcade.app.catalog.GameDtos.GameView;
import com.moyuarcade.app.catalog.GameDtos.UpdateStatusRequest;
import com.moyuarcade.app.catalog.GameDtos.UpsertGameRequest;
import com.moyuarcade.app.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SaCheckRole("ADMIN")
@RestController
@RequestMapping("/api/v1/admin/moyu/games")
public class AdminGameController {
    private final GameService gameService;

    public AdminGameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public ApiResponse<List<GameView>> listAll() {
        return ApiResponse.ok(gameService.listAllForAdmin());
    }

    @PostMapping
    public ApiResponse<GameView> create(@Valid @RequestBody UpsertGameRequest body) {
        return ApiResponse.ok(gameService.createGame(body));
    }

    @PutMapping("/{id}")
    public ApiResponse<GameView> update(@PathVariable Long id, @Valid @RequestBody UpsertGameRequest body) {
        return ApiResponse.ok(gameService.updateGame(id, body));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<GameView> updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest body) {
        return ApiResponse.ok(gameService.updateStatus(id, body.status()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        gameService.deleteGame(id);
        return ApiResponse.ok();
    }

    @PostMapping("/cache/refresh")
    public ApiResponse<Void> refreshCache() {
        gameService.evictCatalogCache();
        return ApiResponse.ok();
    }
}
