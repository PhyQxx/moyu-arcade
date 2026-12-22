package com.moyuarcade.server;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.moyuarcade.app.catalog.GameEntity;
import com.moyuarcade.app.catalog.GameService;
import com.moyuarcade.app.stats.StatsDtos.FlushResult;
import com.moyuarcade.app.stats.StatsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MoyuApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private GameService gameService;

    @Autowired
    private StatsService statsService;

    private String loginAs(String username, String password) throws Exception {
        String body = mapper.writeValueAsString(java.util.Map.of("username", username, "password", password));
        MvcResult res = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andReturn();
        JsonNode json = mapper.readTree(res.getResponse().getContentAsString());
        return "Bearer " + json.at("/data/tokenValue").asText();
    }

    @Test
    void publicCatalogAndAdminToggleVisibilityImmediately() throws Exception {
        mvc.perform(get("/api/v1/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(15)))
                .andExpect(jsonPath("$.data[0].slug").value("life-restart"));

        mvc.perform(get("/api/v1/games").param("category", "成语益智"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].slug").value("handle"));

        String adminToken = loginAs("test_admin", "test_admin_pass_123");
        GameEntity handle = gameService.findBySlug("handle");
        assertNotNull(handle);

        try {
            mvc.perform(patch("/api/v1/admin/moyu/games/" + handle.getId() + "/status")
                            .header("Authorization", adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"status\":\"hidden\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.status").value("hidden"));

            mvc.perform(get("/api/v1/games"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data", hasSize(14)));

            mvc.perform(get("/api/v1/games/handle"))
                    .andExpect(status().isNotFound());
        } finally {
            mvc.perform(patch("/api/v1/admin/moyu/games/" + handle.getId() + "/status")
                            .header("Authorization", adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"status\":\"published\"}"))
                    .andExpect(status().isOk());
        }

        mvc.perform(get("/api/v1/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(15)));
    }

    @Test
    void guestSyncBossConfigSanitizeAndRoleProtection() throws Exception {
        MvcResult regRes = mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"player_sync\",\"password\":\"secret123\",\"nickname\":\"<b>玩家</b>\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.nickname").value("玩家"))
                .andReturn();
        String userToken = "Bearer " + mapper.readTree(regRes.getResponse().getContentAsString()).at("/data/tokenValue").asText();

        mvc.perform(get("/api/v1/admin/moyu/games").header("Authorization", userToken))
                .andExpect(status().isForbidden());

        long now = System.currentTimeMillis();
        String syncBody = """
                {
                  "favorites": ["life-restart", "react-tetris", "unknown-slug"],
                  "recent": [
                    {"slug": "chinese-chess", "ts": %d},
                    {"slug": "handle", "ts": %d}
                  ]
                }
                """.formatted(now, now - 1000);
        mvc.perform(post("/api/v1/me/sync")
                        .header("Authorization", userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(syncBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.favorites", hasSize(2)))
                .andExpect(jsonPath("$.data.recent[0].slug").value("chinese-chess"));

        mvc.perform(put("/api/v1/me/favorites/handle").header("Authorization", userToken))
                .andExpect(status().isOk());
        mvc.perform(delete("/api/v1/me/favorites/react-tetris").header("Authorization", userToken))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/me/favorites").header("Authorization", userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", containsInAnyOrder("life-restart", "handle")));

        String bossPayload = """
                {
                  "mode": "image",
                  "hotkey": "Alt+B",
                  "tabTitle": "<script>x</script>季度汇报",
                  "imageDataUrl": "data:image/png;base64,private"
                }
                """;
        mvc.perform(put("/api/v1/me/boss-config")
                        .header("Authorization", userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bossPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.mode").value("table"))
                .andExpect(jsonPath("$.data.tabTitle").value("x季度汇报"))
                .andExpect(jsonPath("$.data.imageDataUrl").doesNotExist());

        mvc.perform(get("/api/v1/me/boss-config").header("Authorization", userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.mode").value("table"))
                .andExpect(jsonPath("$.data.imageDataUrl").doesNotExist());
    }

    @Test
    void statsBufferFlushLikeDedupAndFeedbackWorkflow() throws Exception {
        mvc.perform(post("/api/v1/games/life-restart/play"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.playCount").value(1));
        mvc.perform(post("/api/v1/games/life-restart/play"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.playCount").value(2));

        FlushResult flushed = statsService.flushPlayDeltas();
        assertTrue(flushed.totalDelta() >= 2);
        GameEntity afterFlush = gameService.findBySlug("life-restart");
        assertTrue(afterFlush.getPlayCount() >= 2);

        mvc.perform(post("/api/v1/games/life-restart/like").header("X-Real-IP", "10.0.0.9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.liked").value(true))
                .andExpect(jsonPath("$.data.likeCount").value(1));
        mvc.perform(post("/api/v1/games/life-restart/like").header("X-Real-IP", "10.0.0.9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.liked").value(false))
                .andExpect(jsonPath("$.data.likeCount").value(1));

        mvc.perform(post("/api/v1/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bad\",\"sourceUrl\":\"http://example.com/repo\"}"))
                .andExpect(status().isBadRequest());

        MvcResult subRes = mvc.perform(post("/api/v1/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"GoodGame\",\"sourceUrl\":\"https://github.com/org/repo\",\"category\":\"怀旧街机\",\"license\":\"MIT\"}"))
                .andExpect(status().isOk())
                .andReturn();
        long subId = mapper.readTree(subRes.getResponse().getContentAsString()).at("/data/id").asLong();

        MvcResult repRes = mvc.perform(post("/api/v1/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"gameSlug\":\"handle\",\"type\":\"broken\",\"content\":\"黑屏了\"}"))
                .andExpect(status().isOk())
                .andReturn();
        long repId = mapper.readTree(repRes.getResponse().getContentAsString()).at("/data/id").asLong();

        String adminToken = loginAs("test_admin", "test_admin_pass_123");
        mvc.perform(patch("/api/v1/admin/moyu/submissions/" + subId + "/status")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"approved\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("approved"));

        mvc.perform(patch("/api/v1/admin/moyu/reports/" + repId + "/status")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"resolved\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("resolved"));
    }
}
