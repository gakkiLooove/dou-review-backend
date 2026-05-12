package com.doureview.modules.analytics.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doureview.common.api.Result;
import com.doureview.modules.auth.entity.SysUser;
import com.doureview.modules.auth.mapper.SysUserMapper;
import com.doureview.modules.content.entity.Movie;
import com.doureview.modules.content.mapper.MovieMapper;
import com.doureview.modules.moderation.entity.ContentReport;
import com.doureview.modules.moderation.mapper.ContentReportMapper;
import com.doureview.modules.review.entity.Review;
import com.doureview.modules.review.mapper.ReviewMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/analytics")
public class AnalyticsController {

    private final SysUserMapper sysUserMapper;
    private final MovieMapper movieMapper;
    private final ReviewMapper reviewMapper;
    private final ContentReportMapper contentReportMapper;

    public AnalyticsController(SysUserMapper sysUserMapper,
                               MovieMapper movieMapper,
                               ReviewMapper reviewMapper,
                               ContentReportMapper contentReportMapper) {
        this.sysUserMapper = sysUserMapper;
        this.movieMapper = movieMapper;
        this.reviewMapper = reviewMapper;
        this.contentReportMapper = contentReportMapper;
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.success(Map.of(
                "userCount", sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()),
                "movieCount", movieMapper.selectCount(new LambdaQueryWrapper<Movie>().eq(Movie::getIsDeleted, 0)),
                "reviewCount", reviewMapper.selectCount(new LambdaQueryWrapper<Review>().eq(Review::getIsDeleted, 0)),
                "pendingReportCount", contentReportMapper.selectCount(new LambdaQueryWrapper<ContentReport>()
                        .eq(ContentReport::getStatus, 0)
                        .eq(ContentReport::getIsDeleted, 0))
        ));
    }
}
