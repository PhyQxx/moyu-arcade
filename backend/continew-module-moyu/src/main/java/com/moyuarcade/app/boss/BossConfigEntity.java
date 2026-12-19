package com.moyuarcade.app.boss;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.moyuarcade.app.common.JsonbStringTypeHandler;

import java.time.OffsetDateTime;

@TableName(value = "moyu_boss_configs", autoResultMap = true)
public class BossConfigEntity {
    @TableId(type = IdType.INPUT)
    private Long userId;
    @TableField(typeHandler = JsonbStringTypeHandler.class)
    private String configJson;
    private OffsetDateTime updatedAt;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getConfigJson() { return configJson; }
    public void setConfigJson(String configJson) { this.configJson = configJson; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
