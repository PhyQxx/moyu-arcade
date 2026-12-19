package com.moyuarcade.app.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.OffsetDateTime;
import java.util.List;

public final class GameDtos {
    private GameDtos() {}

    public record GameView(
            Long id,
            String slug,
            String name,
            String category,
            List<String> tags,
            String description,
            String entryUrl,
            String coverUrl,
            String orientation,
            boolean mobileReady,
            String playersMode,
            String author,
            String sourceUrl,
            String license,
            String licenseStatus,
            int repoStars,
            OffsetDateTime repoUpdatedAt,
            long playCount,
            int likeCount,
            String status,
            int sortOrder
    ) {}

    public record UpsertGameRequest(
            @NotBlank(message = "slug 不能为空")
            @Pattern(regexp = "^[a-z0-9-]+$", message = "slug 仅支持小写字母、数字和短横线")
            String slug,
            @NotBlank(message = "游戏名称不能为空")
            String name,
            @NotBlank(message = "分类不能为空")
            String category,
            List<String> tags,
            String description,
            String entryUrl,
            String coverUrl,
            String orientation,
            Boolean mobileReady,
            String playersMode,
            String author,
            @NotBlank(message = "上游仓库地址不能为空")
            String sourceUrl,
            String license,
            String licenseStatus,
            String status,
            Integer sortOrder
    ) {}

    public record UpdateStatusRequest(
            @NotBlank(message = "状态不能为空")
            @Pattern(regexp = "^(draft|published|hidden)$", message = "状态必须为 draft / published / hidden")
            String status
    ) {}
}
