package com.moyuarcade.app.member;

import com.baomidou.mybatisplus.annotation.TableName;

import java.time.OffsetDateTime;

@TableName("moyu_play_history")
public class PlayHistoryEntity {
    private Long userId;
    private Long gameId;
    private OffsetDateTime lastPlayedAt;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }
    public OffsetDateTime getLastPlayedAt() { return lastPlayedAt; }
    public void setLastPlayedAt(OffsetDateTime lastPlayedAt) { this.lastPlayedAt = lastPlayedAt; }
}
