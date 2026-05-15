package com.doureview.modules.moderation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.doureview.common.api.PageVO;
import com.doureview.common.cache.CacheKeys;
import com.doureview.common.cache.CacheService;
import com.doureview.common.constants.ErrorCode;
import com.doureview.common.exception.BizException;
import com.doureview.common.util.SecurityUtil;
import com.doureview.events.DomainEvent;
import com.doureview.events.DomainEventPublisher;
import com.doureview.events.DomainEventTypes;
import com.doureview.modules.auth.entity.SysUser;
import com.doureview.modules.auth.mapper.SysUserMapper;
import com.doureview.modules.moderation.dto.CreateReportDTO;
import com.doureview.modules.moderation.dto.DecideReportDTO;
import com.doureview.modules.moderation.dto.ModerateReviewDTO;
import com.doureview.modules.moderation.dto.ReportQueryDTO;
import com.doureview.modules.moderation.entity.ContentReport;
import com.doureview.modules.moderation.entity.ModerationTask;
import com.doureview.modules.moderation.entity.SensitiveWord;
import com.doureview.modules.moderation.entity.UserPenalty;
import com.doureview.modules.moderation.mapper.ContentReportMapper;
import com.doureview.modules.moderation.mapper.ModerationTaskMapper;
import com.doureview.modules.moderation.mapper.SensitiveWordMapper;
import com.doureview.modules.moderation.mapper.UserPenaltyMapper;
import com.doureview.modules.moderation.service.ModerationService;
import com.doureview.modules.moderation.vo.ReportVO;
import com.doureview.modules.notification.service.NotificationService;
import com.doureview.modules.review.entity.Review;
import com.doureview.modules.review.mapper.ReviewMapper;
import com.doureview.modules.review.service.ReviewService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ModerationServiceImpl implements ModerationService {

    private static final int NOT_DELETED = 0;
    private static final int REPORT_PENDING = 0;
    private static final int REPORT_ACCEPTED = 1;
    private static final int REPORT_REJECTED = 2;

    private final ContentReportMapper contentReportMapper;
    private final ModerationTaskMapper moderationTaskMapper;
    private final SensitiveWordMapper sensitiveWordMapper;
    private final UserPenaltyMapper userPenaltyMapper;
    private final SysUserMapper sysUserMapper;
    private final ReviewMapper reviewMapper;
    private final ReviewService reviewService;
    private final NotificationService notificationService;
    private final CacheService cacheService;
    private final DomainEventPublisher domainEventPublisher;

    public ModerationServiceImpl(ContentReportMapper contentReportMapper,
                                 ModerationTaskMapper moderationTaskMapper,
                                 SensitiveWordMapper sensitiveWordMapper,
                                 UserPenaltyMapper userPenaltyMapper,
                                 SysUserMapper sysUserMapper,
                                 ReviewMapper reviewMapper,
                                 ReviewService reviewService,
                                 NotificationService notificationService,
                                 CacheService cacheService,
                                 DomainEventPublisher domainEventPublisher) {
        this.contentReportMapper = contentReportMapper;
        this.moderationTaskMapper = moderationTaskMapper;
        this.sensitiveWordMapper = sensitiveWordMapper;
        this.userPenaltyMapper = userPenaltyMapper;
        this.sysUserMapper = sysUserMapper;
        this.reviewMapper = reviewMapper;
        this.reviewService = reviewService;
        this.notificationService = notificationService;
        this.cacheService = cacheService;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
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

    @Override
    public PageVO<ReportVO> queryReports(ReportQueryDTO dto) {
        LambdaQueryWrapper<ContentReport> wrapper = new LambdaQueryWrapper<ContentReport>()
                .eq(ContentReport::getIsDeleted, NOT_DELETED)
                .orderByDesc(ContentReport::getCreatedAt)
                .orderByDesc(ContentReport::getId);
        if (dto.getStatus() != null) {
            wrapper.eq(ContentReport::getStatus, dto.getStatus());
        }
        if (StringUtils.hasText(dto.getTargetType())) {
            wrapper.eq(ContentReport::getTargetType, dto.getTargetType().trim().toUpperCase());
        }
        Page<ContentReport> page = contentReportMapper.selectPage(new Page<>(safePageNo(dto.getPageNo()), safePageSize(dto.getPageSize())), wrapper);
        Map<Long, SysUser> userMap = page.getRecords().isEmpty()
                ? Map.of()
                : sysUserMapper.selectBatchIds(page.getRecords().stream().map(ContentReport::getReporterId).collect(Collectors.toSet()))
                        .stream()
                        .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        List<ReportVO> records = page.getRecords().stream()
                .map(report -> {
                    SysUser reporter = userMap.get(report.getReporterId());
                    return new ReportVO(
                            report.getId(),
                            report.getTargetType(),
                            report.getTargetId(),
                            report.getReporterId(),
                            reporter == null ? null : reporter.getNickname(),
                            report.getReason(),
                            report.getEvidence(),
                            report.getStatus(),
                            report.getCreatedAt()
                    );
                })
                .toList();
        return new PageVO<>(page.getTotal(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void decideReport(Long reportId, DecideReportDTO dto) {
        ContentReport report = contentReportMapper.selectOne(new LambdaQueryWrapper<ContentReport>()
                .eq(ContentReport::getId, reportId)
                .eq(ContentReport::getIsDeleted, NOT_DELETED));
        if (report == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "Report not found");
        }
        String decision = dto.getDecision().trim().toUpperCase();
        if ("ACCEPT".equals(decision)) {
            report.setStatus(REPORT_ACCEPTED);
            applyAcceptedReport(report, dto.getReason());
        } else if ("REJECT".equals(decision)) {
            report.setStatus(REPORT_REJECTED);
        } else {
            throw new BizException(ErrorCode.BAD_REQUEST, "Decision must be ACCEPT or REJECT");
        }
        contentReportMapper.updateById(report);
        cacheService.delete(CacheKeys.dashboardMetrics());

        List<ModerationTask> tasks = moderationTaskMapper.selectList(new LambdaQueryWrapper<ModerationTask>()
                .eq(ModerationTask::getTargetType, report.getTargetType())
                .eq(ModerationTask::getTargetId, report.getTargetId())
                .eq(ModerationTask::getStatus, REPORT_PENDING));
        for (ModerationTask task : tasks) {
            task.setDecision(decision);
            task.setDecisionReason(dto.getReason());
            task.setStatus(report.getStatus());
            task.setAssigneeId(SecurityUtil.currentUserId());
            moderationTaskMapper.updateById(task);
        }
        DomainEvent event = DomainEvent.of(DomainEventTypes.REPORT_DECIDED);
        event.setTargetType(report.getTargetType());
        event.setTargetId(report.getTargetId());
        event.setAction(decision);
        event.setActorId(SecurityUtil.currentUserId());
        domainEventPublisher.publishAfterCommit(event);
    }

    @Override
    public List<SensitiveWord> querySensitiveWords() {
        return sensitiveWordMapper.selectList(new LambdaQueryWrapper<SensitiveWord>().orderByDesc(SensitiveWord::getSeverity));
    }

    private void applyAcceptedReport(ContentReport report, String reason) {
        if (!"REVIEW".equals(report.getTargetType())) {
            return;
        }
        Review review = reviewMapper.selectById(report.getTargetId());
        if (review == null) {
            return;
        }
        ModerateReviewDTO dto = new ModerateReviewDTO();
        dto.setAction("REJECT");
        dto.setReason(reason == null ? "举报成立" : reason);
        reviewService.moderateReview(review.getId(), dto);

        UserPenalty penalty = new UserPenalty();
        penalty.setUserId(review.getUserId());
        penalty.setPenaltyType("CONTENT_VIOLATION");
        penalty.setReason(reason == null ? report.getReason() : reason);
        penalty.setStartTime(LocalDateTime.now());
        penalty.setStatus(1);
        userPenaltyMapper.insert(penalty);

        notificationService.createNotification(review.getUserId(), "moderation", "影评处理通知", "你的影评因举报成立已被处理", "REVIEW", review.getId());
    }

    private long safePageNo(Integer pageNo) {
        return pageNo == null || pageNo < 1 ? 1 : pageNo;
    }

    private long safePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return 10;
        }
        return Math.min(pageSize, 100);
    }
}
