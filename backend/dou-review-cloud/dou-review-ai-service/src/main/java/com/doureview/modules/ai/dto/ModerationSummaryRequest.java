package com.doureview.modules.ai.dto;

import jakarta.validation.constraints.AssertTrue;

public class ModerationSummaryRequest {

    private Long reviewId;
    private Long reportId;

    public Long getReviewId() {
        return reviewId;
    }

    public void setReviewId(Long reviewId) {
        this.reviewId = reviewId;
    }

    public Long getReportId() {
        return reportId;
    }

    public void setReportId(Long reportId) {
        this.reportId = reportId;
    }

    @AssertTrue(message = "reviewId or reportId is required")
    public boolean hasTarget() {
        return reviewId != null || reportId != null;
    }
}
