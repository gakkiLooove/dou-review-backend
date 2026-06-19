package com.doureview.modules.notification.service;

import com.doureview.modules.notification.vo.NotificationVO;

import java.util.List;

public interface NotificationService {

    void createNotification(Long userId, String type, String title, String content, String bizType, Long bizId);

    List<NotificationVO> queryMyNotifications();

    Long queryUnreadCount();

    void markRead(Long notificationId);

    void deleteRead(Long notificationId);

    int deleteAllRead();
}
