package com.doureview.common.cache;

public final class CacheKeys {

    private CacheKeys() {
    }

    public static String movieDetail(Long movieId, boolean admin) {
        return "dou-review:movie:detail:" + (admin ? "admin:" : "user:") + movieId;
    }

    public static String reviewDetail(Long reviewId) {
        return "dou-review:review:detail:" + reviewId;
    }

    public static String dashboardMetrics() {
        return "dou-review:admin:dashboard:metrics";
    }

    public static String notificationUnread(Long userId) {
        return "dou-review:notification:unread:" + userId;
    }

    public static String recommendations(Long userId) {
        return "dou-review:recommendations:" + userId;
    }
}
