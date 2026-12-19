package com.moyuarcade.app.member;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.moyuarcade.app.common.ApiResponse;
import com.moyuarcade.app.member.MemberDtos.MemberStateView;
import com.moyuarcade.app.member.MemberDtos.MemberSyncRequest;
import com.moyuarcade.app.member.MemberDtos.RecentPlayItem;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SaCheckLogin
@RestController
@RequestMapping("/api/v1/me")
public class MemberController {
    private final MemberService svc;

    public MemberController(MemberService svc) {
        this.svc = svc;
    }

    @GetMapping("/favorites")
    public ApiResponse<List<String>> favs() {
        return ApiResponse.ok(svc.listFavorites(StpUtil.getLoginIdAsLong()));
    }

    @PutMapping("/favorites/{slug}")
    public ApiResponse<Void> addFav(@PathVariable String slug) {
        svc.addFavorite(StpUtil.getLoginIdAsLong(), slug);
        return ApiResponse.ok();
    }

    @DeleteMapping("/favorites/{slug}")
    public ApiResponse<Void> delFav(@PathVariable String slug) {
        svc.removeFavorite(StpUtil.getLoginIdAsLong(), slug);
        return ApiResponse.ok();
    }

    @GetMapping("/recent")
    public ApiResponse<List<RecentPlayItem>> recent() {
        return ApiResponse.ok(svc.listRecent(StpUtil.getLoginIdAsLong()));
    }

    @DeleteMapping("/recent")
    public ApiResponse<Void> clearRecent() {
        svc.clearRecent(StpUtil.getLoginIdAsLong());
        return ApiResponse.ok();
    }

    @PostMapping("/sync")
    public ApiResponse<MemberStateView> sync(@RequestBody MemberSyncRequest body) {
        return ApiResponse.ok(svc.syncGuestData(StpUtil.getLoginIdAsLong(), body));
    }
}
