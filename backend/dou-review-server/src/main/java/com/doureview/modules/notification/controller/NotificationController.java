package com.doureview.modules.notification.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.notification.vo.NotificationVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user/notifications")
public class NotificationController {

    @GetMapping
    public Result<List<NotificationVO>> queryNotifications() {
        return Result.success(List.of(
                new NotificationVO(1L, "interaction", "Your review got a new like"),
                new NotificationVO(2L, "system", "Welcome to dou-review")
        ));
    }
}
