package com.moyuarcade.app.feedback;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.moyuarcade.app.catalog.GameEntity;
import com.moyuarcade.app.catalog.GameMapper;
import com.moyuarcade.app.common.BusinessException;
import com.moyuarcade.app.common.SanitizeUtils;
import com.moyuarcade.app.feedback.FeedbackDtos.CreateReportRequest;
import com.moyuarcade.app.feedback.FeedbackDtos.CreateSubmissionRequest;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

@Service
public class FeedbackService {
    private static final Set<String> REPORT_STATUSES = Set.of("open", "resolved", "closed");
    private static final Set<String> SUBMISSION_STATUSES = Set.of("pending", "approved", "rejected");

    private final GameReportMapper reportMapper;
    private final GameSubmissionMapper submissionMapper;
    private final GameMapper gameMapper;

    public FeedbackService(GameReportMapper reportMapper,
                           GameSubmissionMapper submissionMapper,
                           GameMapper gameMapper) {
        this.reportMapper = reportMapper;
        this.submissionMapper = submissionMapper;
        this.gameMapper = gameMapper;
    }

    public GameReportEntity createReport(CreateReportRequest req) {
        Long gameId = null;
        if (req.gameSlug() != null && !req.gameSlug().isBlank()) {
            GameEntity g = gameMapper.selectOne(
                    new LambdaQueryWrapper<GameEntity>().eq(GameEntity::getSlug, req.gameSlug().trim())
            );
            if (g != null) gameId = g.getId();
        }
        GameReportEntity entity = new GameReportEntity();
        entity.setGameId(gameId);
        entity.setType(req.type().trim());
        entity.setContent(SanitizeUtils.stripHtmlTags(req.content().trim()));
        entity.setContact(req.contact() != null ? SanitizeUtils.stripHtmlTags(req.contact().trim()) : null);
        entity.setStatus("open");
        entity.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        reportMapper.insert(entity);
        return entity;
    }

    public GameSubmissionEntity createSubmission(CreateSubmissionRequest req, Long optionalUserId) {
        if (!SanitizeUtils.isValidHttpsUrl(req.sourceUrl())) {
            throw new BusinessException(400, "仓库地址必须为合法的 https:// 链接");
        }
        GameSubmissionEntity entity = new GameSubmissionEntity();
        entity.setName(SanitizeUtils.stripHtmlTags(req.name().trim()));
        entity.setSourceUrl(req.sourceUrl().trim());
        entity.setCategory(req.category() != null ? SanitizeUtils.stripHtmlTags(req.category().trim()) : "");
        entity.setLicense(req.license() != null && !req.license().isBlank()
                ? SanitizeUtils.stripHtmlTags(req.license().trim())
                : "待确认");
        entity.setNote(req.note() != null ? SanitizeUtils.stripHtmlTags(req.note().trim()) : "");
        entity.setUserId(optionalUserId);
        entity.setStatus("pending");
        entity.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        submissionMapper.insert(entity);
        return entity;
    }

    public List<GameReportEntity> listReports() {
        return reportMapper.selectList(
                new LambdaQueryWrapper<GameReportEntity>().orderByDesc(GameReportEntity::getCreatedAt, GameReportEntity::getId)
        );
    }

    public GameReportEntity updateReportStatus(Long id, String status) {
        if (!REPORT_STATUSES.contains(status)) {
            throw new BusinessException(400, "反馈状态不合法，可选: open / resolved / closed");
        }
        GameReportEntity row = reportMapper.selectById(id);
        if (row == null) throw new BusinessException(404, "反馈记录不存在");
        row.setStatus(status);
        reportMapper.updateById(row);
        return row;
    }

    public List<GameSubmissionEntity> listSubmissions() {
        return submissionMapper.selectList(
                new LambdaQueryWrapper<GameSubmissionEntity>()
                        .orderByDesc(GameSubmissionEntity::getCreatedAt, GameSubmissionEntity::getId)
        );
    }

    public GameSubmissionEntity updateSubmissionStatus(Long id, String status) {
        if (!SUBMISSION_STATUSES.contains(status)) {
            throw new BusinessException(400, "投稿状态不合法，可选: pending / approved / rejected");
        }
        GameSubmissionEntity row = submissionMapper.selectById(id);
        if (row == null) throw new BusinessException(404, "投稿记录不存在");
        row.setStatus(status);
        submissionMapper.updateById(row);
        return row;
    }
}
