package com.moyuarcade.app.member;

import java.util.List;

public final class MemberDtos {
    private MemberDtos() {}

    public record RecentPlayItem(String slug, long ts) {}

    public record MemberSyncRequest(List<String> favorites, List<RecentPlayItem> recent) {}

    public record MemberStateView(List<String> favorites, List<RecentPlayItem> recent) {}
}
