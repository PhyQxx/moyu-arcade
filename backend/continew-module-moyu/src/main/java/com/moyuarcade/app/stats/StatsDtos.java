package com.moyuarcade.app.stats;

public final class StatsDtos {
    private StatsDtos() {}

    public record PlayResult(String slug, long playCount) {}

    public record LikeResult(String slug, int likeCount, boolean liked) {}

    public record FlushResult(int flushedGames, long totalDelta) {}
}
