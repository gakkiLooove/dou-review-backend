package com.doureview.modules.notification.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.notification.service.NotificationService;
import com.doureview.modules.notification.vo.NotificationVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public Result<List<NotificationVO>> queryNotifications() {
        return Result.success(notificationService.queryMyNotifications());
    }

    @GetMapping("/unread-count")
    public Result<Long> queryUnreadCount() {
        return Result.success(notificationService.queryUnreadCount());
    }

    @PutMapping("/{notificationId}/read")
    public Result<Void> markRead(@PathVariable("notificationId") Long notificationId) {
        notificationService.markRead(notificationId);
        return Result.success(null);
    }

    @DeleteMapping("/{notificationId}")
    public Result<Void> deleteRead(@PathVariable("notificationId") Long notificationId) {
        notificationService.deleteRead(notificationId);
        return Result.success(null);
    }

    @DeleteMapping("/read")
    public Result<Integer> deleteAllRead() {
        return Result.success(notificationService.deleteAllRead());
    }
}
