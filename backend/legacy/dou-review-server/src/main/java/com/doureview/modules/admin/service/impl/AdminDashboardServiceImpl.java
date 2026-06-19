package com.doureview.modules.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doureview.common.cache.CacheKeys;
import com.doureview.common.cache.CacheService;
import com.doureview.modules.admin.service.AdminDashboardService;
import com.doureview.modules.admin.vo.DashboardMetricsVO;
import com.doureview.modules.auth.entity.SysUser;
import com.doureview.modules.auth.mapper.SysUserMapper;
import com.doureview.modules.moderation.entity.ContentReport;
import com.doureview.modules.moderation.mapper.ContentReportMapper;
import com.doureview.modules.review.entity.Review;
import com.doureview.modules.review.mapper.ReviewMapper;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final SysUserMapper sysUserMapper;
    private final ReviewMapper reviewMapper;
    private final ContentReportMapper contentReportMapper;
    private final CacheService cacheService;

    public AdminDashboardServiceImpl(SysUserMapper sysUserMapper,
                                     ReviewMapper reviewMapper,
                                     ContentReportMapper contentReportMapper,
                                     CacheService cacheService) {
        this.sysUserMapper = sysUserMapper;
        this.reviewMapper = reviewMapper;
        this.contentReportMapper = contentReportMapper;
        this.cacheService = cacheService;
    }

    @Override
    public DashboardMetricsVO queryMetrics() {
        return cacheService.getOrLoad(CacheKeys.dashboardMetrics(), DashboardMetricsVO.class, Duration.ofMinutes(2), () -> {
            long userCount = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>());
            long reviewCount = reviewMapper.selectCount(new LambdaQueryWrapper<Review>().eq(Review::getIsDeleted, 0));
            long pendingReportCount = contentReportMapper.selectCount(new LambdaQueryWrapper<ContentReport>()
                    .eq(ContentReport::getStatus, 0)
                    .eq(ContentReport::getIsDeleted, 0));
            return new DashboardMetricsVO(userCount, reviewCount, pendingReportCount);
        });
    }
}
