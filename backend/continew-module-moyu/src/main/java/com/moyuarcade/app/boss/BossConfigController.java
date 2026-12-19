package com.moyuarcade.app.boss;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.moyuarcade.app.common.ApiResponse;
import org.springframework.web.bind.annotation.*;

@SaCheckLogin
@RestController
@RequestMapping("/api/v1/me/boss-config")
public class BossConfigController {
    private final BossConfigService service;

    public BossConfigController(BossConfigService service) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<JsonNode> get() {
        return ApiResponse.ok(service.getConfig(StpUtil.getLoginIdAsLong()));
    }

    @PutMapping
    public ApiResponse<ObjectNode> save(@RequestBody JsonNode body) {
        return ApiResponse.ok(service.saveConfig(StpUtil.getLoginIdAsLong(), body));
    }
}
