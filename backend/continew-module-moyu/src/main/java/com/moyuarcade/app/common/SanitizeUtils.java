package com.moyuarcade.app.common;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Pattern;

public final class SanitizeUtils {
    private static final Pattern HTML_TAG_PATTERN = Pattern.compile("<[^>]*>");

    private SanitizeUtils() {}

    public static String stripHtmlTags(String input) {
        if (input == null) return "";
        return HTML_TAG_PATTERN.matcher(input).replaceAll("");
    }

    public static boolean isValidHttpsUrl(String raw) {
        if (raw == null || raw.isBlank()) return false;
        try {
            URI uri = URI.create(raw.trim());
            return "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null
                    && uri.getHost().contains(".");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 强制剥离老板键私人截图字段（imageDataUrl）并清洗所有文本字段 HTML 标签。
     */
    public static ObjectNode sanitizeBossConfig(JsonNode raw, ObjectMapper mapper) {
        ObjectNode out = mapper.createObjectNode();
        if (raw == null || !raw.isObject()) {
            throw new BusinessException(400, "老板键配置必须为 JSON 对象");
        }
        Iterator<Map.Entry<String, JsonNode>> fields = raw.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            String key = entry.getKey();
            if ("imageDataUrl".equalsIgnoreCase(key) || "image".equalsIgnoreCase(key)) {
                continue;
            }
            JsonNode value = entry.getValue();
            if ("mode".equals(key)) {
                String mode = value.asText("table");
                out.put("mode", "image".equalsIgnoreCase(mode) ? "table" : stripHtmlTags(mode));
            } else {
                out.set(key, sanitizeNode(value, mapper));
            }
        }
        if (!out.has("mode")) {
            out.put("mode", "table");
        }
        return out;
    }

    private static JsonNode sanitizeNode(JsonNode node, ObjectMapper mapper) {
        if (node == null || node.isNull()) return mapper.nullNode();
        if (node.isTextual()) {
            return mapper.getNodeFactory().textNode(stripHtmlTags(node.asText()));
        }
        if (node.isArray()) {
            ArrayNode arr = mapper.createArrayNode();
            for (JsonNode item : node) {
                arr.add(sanitizeNode(item, mapper));
            }
            return arr;
        }
        if (node.isObject()) {
            ObjectNode obj = mapper.createObjectNode();
            node.fields().forEachRemaining(e -> {
                if (!"imageDataUrl".equalsIgnoreCase(e.getKey())) {
                    obj.set(e.getKey(), sanitizeNode(e.getValue(), mapper));
                }
            });
            return obj;
        }
        return node;
    }
}
