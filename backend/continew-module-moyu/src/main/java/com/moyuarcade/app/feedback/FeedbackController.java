package com.moyuarcade.app.feedback;

import cn.dev33.satoken.stp.StpUtil;
import com.moyuarcade.app.common.ApiResponse;
import com.moyuarcade.app.common.RateLimitService;
import com.moyuarcade.app.feedback.FeedbackDtos.CreateReportRequest;
import com.moyuarcade.app.feedback.FeedbackDtos.CreateSubmissionRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1")
public class FeedbackController {
    private static final Duration LIMIT_WIN = Duration.ofSeconds(60);

    private final FeedbackService service;
    private final RateLimitService rateLimit;

    public FeedbackController(FeedbackService service, RateLimitService rateLimit) {
        this.service = service;
        this.rateLimit = rateLimit;
    }

    @PostMapping("/reports")
    public ApiResponse<GameReportEntity> submitReport(@Valid @RequestBody CreateReportRequest body, HttpServletRequest req) {
        rateLimit.checkLimit(req, "reports", 10, LIMIT_WIN);
        return ApiResponse.ok(service.createReport(body));
    }

    @PostMapping("/submissions")
    public ApiResponse<GameSubmissionEntity> submitGame(@Valid @RequestBody CreateSubmissionRequest body, HttpServletRequest req) {
        rateLimit.checkLimit(req, "submissions", 10, LIMIT_WIN);
        Long uid = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
        return ApiResponse.ok(service.createSubmission(body, uid));
    }
}
