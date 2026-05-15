package com.doureview.modules.admin.vo;

public class DashboardMetricsVO {

    private long userCount;
    private long reviewCount;
    private long pendingReportCount;

    public DashboardMetricsVO() {
    }

    public DashboardMetricsVO(long userCount, long reviewCount, long pendingReportCount) {
        this.userCount = userCount;
        this.reviewCount = reviewCount;
        this.pendingReportCount = pendingReportCount;
    }

    public long getUserCount() {
        return userCount;
    }

    public long getReviewCount() {
        return reviewCount;
    }

    public long getPendingReportCount() {
        return pendingReportCount;
    }

    public void setUserCount(long userCount) {
        this.userCount = userCount;
    }

    public void setReviewCount(long reviewCount) {
        this.reviewCount = reviewCount;
    }

    public void setPendingReportCount(long pendingReportCount) {
        this.pendingReportCount = pendingReportCount;
    }
}
