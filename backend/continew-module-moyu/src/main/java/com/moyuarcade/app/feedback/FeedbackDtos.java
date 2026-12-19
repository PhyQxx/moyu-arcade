package com.moyuarcade.app.feedback;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public final class FeedbackDtos {
    private FeedbackDtos() {}

    public record CreateReportRequest(
            String gameSlug,
            @NotBlank(message = "反馈类型不能为空")
            @Pattern(regexp = "^(broken|copyright|mobile|other)$", message = "反馈类型不合法")
            String type,
            @NotBlank(message = "反馈内容不能为空")
            String content,
            String contact
    ) {}

    public record CreateSubmissionRequest(
            @NotBlank(message = "游戏名称不能为空")
            String name,
            @NotBlank(message = "仓库地址不能为空")
            String sourceUrl,
            String category,
            String license,
            String note
    ) {}

    public record UpdateStatusRequest(
            @NotBlank(message = "状态不能为空")
            String status
    ) {}
}
