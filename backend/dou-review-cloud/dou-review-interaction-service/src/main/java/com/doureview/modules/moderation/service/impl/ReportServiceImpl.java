package com.doureview.modules.moderation.service.impl;

import com.doureview.common.cache.CacheKeys;
import com.doureview.common.cache.CacheService;
import com.doureview.common.util.SecurityUtil;
import com.doureview.modules.moderation.dto.CreateReportDTO;
import com.doureview.modules.moderation.entity.ContentReport;
import com.doureview.modules.moderation.entity.ModerationTask;
import com.doureview.modules.moderation.mapper.ContentReportMapper;
import com.doureview.modules.moderation.mapper.ModerationTaskMapper;
import com.doureview.modules.moderation.service.ReportService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportServiceImpl implements ReportService {

    private static final int NOT_DELETED = 0;
    private static final int REPORT_PENDING = 0;

    private final ContentReportMapper contentReportMapper;
    private final ModerationTaskMapper moderationTaskMapper;
    private final CacheService cacheService;

    public ReportServiceImpl(ContentReportMapper contentReportMapper,
                             ModerationTaskMapper moderationTaskMapper,
                             CacheService cacheService) {
        this.contentReportMapper = contentReportMapper;
        this.moderationTaskMapper = moderationTaskMapper;
        this.cacheService = cacheService;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long createReport(CreateReportDTO dto) {
        ContentReport report = new ContentReport();
        report.setTargetType(dto.getTargetType().trim().toUpperCase());
        report.setTargetId(dto.getTargetId());
        report.setReporterId(SecurityUtil.currentUserId());
        report.setReason(dto.getReason().trim());
        report.setEvidence(dto.getEvidence());
        report.setStatus(REPORT_PENDING);
        report.setIsDeleted(NOT_DELETED);
        contentReportMapper.insert(report);

        ModerationTask task = new ModerationTask();
        task.setTargetType(report.getTargetType());
        task.setTargetId(report.getTargetId());
        task.setStatus(REPORT_PENDING);
        moderationTaskMapper.insert(task);

        cacheService.delete(CacheKeys.dashboardMetrics());
        return report.getId();
    }
}
