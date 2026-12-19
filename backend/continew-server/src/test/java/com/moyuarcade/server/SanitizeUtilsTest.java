package com.moyuarcade.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.moyuarcade.app.common.SanitizeUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SanitizeUtilsTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void stripsHtmlAndRejectsUnsafeUrls() {
        assertEquals("alert(1)Hello", SanitizeUtils.stripHtmlTags("<script>alert(1)</script><b>Hello</b>"));
        assertTrue(SanitizeUtils.isValidHttpsUrl("https://github.com/antfu/handle"));
        assertFalse(SanitizeUtils.isValidHttpsUrl("http://github.com/antfu/handle"));
        assertFalse(SanitizeUtils.isValidHttpsUrl("javascript:alert(1)"));
    }

    @Test
    void stripsBossImageFieldsAndDowngradesMode() throws Exception {
        var raw = mapper.readTree("""
                {
                  "mode": "image",
                  "hotkey": "Alt+B",
                  "tabTitle": "<b>周报</b>",
                  "imageDataUrl": "data:image/png;base64,secret",
                  "nested": { "imageDataUrl": "leak", "text": "<i>ok</i>" }
                }
                """);
        ObjectNode cleaned = SanitizeUtils.sanitizeBossConfig(raw, mapper);
        assertEquals("table", cleaned.get("mode").asText());
        assertEquals("周报", cleaned.get("tabTitle").asText());
        assertFalse(cleaned.has("imageDataUrl"));
        assertFalse(cleaned.get("nested").has("imageDataUrl"));
        assertEquals("ok", cleaned.get("nested").get("text").asText());
    }
}
