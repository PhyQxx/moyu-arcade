package com.moyuarcade.app.feedback;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.moyuarcade.app.common.ApiResponse;
import com.moyuarcade.app.feedback.FeedbackDtos.UpdateStatusRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SaCheckRole("ADMIN")
@RestController
@RequestMapping("/api/v1/admin/moyu")
public class AdminFeedbackController {
    private final FeedbackService service;

    public AdminFeedbackController(FeedbackService service) {
        this.service = service;
    }

    @GetMapping("/reports")
    public ApiResponse<List<GameReportEntity>> listReports() {
        return ApiResponse.ok(service.listReports());
    }

    @PatchMapping("/reports/{id}/status")
    public ApiResponse<GameReportEntity> updateReport(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest body) {
        return ApiResponse.ok(service.updateReportStatus(id, body.status()));
    }

    @GetMapping("/submissions")
    public ApiResponse<List<GameSubmissionEntity>> listSubmissions() {
        return ApiResponse.ok(service.listSubmissions());
    }

    @PatchMapping("/submissions/{id}/status")
    public ApiResponse<GameSubmissionEntity> updateSubmission(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest body) {
        return ApiResponse.ok(service.updateSubmissionStatus(id, body.status()));
    }
}
