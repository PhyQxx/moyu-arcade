package com.moyuarcade.app.boss;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.moyuarcade.app.common.BusinessException;
import com.moyuarcade.app.common.SanitizeUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Service
public class BossConfigService {
    private final BossConfigMapper mapper;
    private final ObjectMapper objectMapper;

    public BossConfigService(BossConfigMapper mapper, ObjectMapper objectMapper) {
        this.mapper = mapper;
        this.objectMapper = objectMapper;
    }

    public JsonNode getConfig(Long userId) {
        BossConfigEntity row = mapper.selectById(userId);
        if (row == null || row.getConfigJson() == null || row.getConfigJson().isBlank()) {
            return null;
        }
        try {
            return objectMapper.readTree(row.getConfigJson());
        } catch (Exception e) {
            return null;
        }
    }

    @Transactional
    public ObjectNode saveConfig(Long userId, JsonNode raw) {
        ObjectNode cleaned = SanitizeUtils.sanitizeBossConfig(raw, objectMapper);
        String json;
        try {
            json = objectMapper.writeValueAsString(cleaned);
        } catch (Exception e) {
            throw new BusinessException(400, "老板键配置序列化失败");
        }
        BossConfigEntity existing = mapper.selectById(userId);
        if (existing == null) {
            BossConfigEntity row = new BossConfigEntity();
            row.setUserId(userId);
            row.setConfigJson(json);
            row.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
            mapper.insert(row);
        } else {
            existing.setConfigJson(json);
            existing.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
            mapper.updateById(existing);
        }
        return cleaned;
    }
}
