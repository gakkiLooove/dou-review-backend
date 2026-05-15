package com.doureview.modules.notification.service.impl;

import com.doureview.common.cache.CacheKeys;
import com.doureview.common.cache.CacheService;
import com.doureview.modules.notification.entity.Notification;
import com.doureview.modules.notification.mapper.NotificationMapper;
import com.doureview.modules.notification.service.NotificationService;
import com.doureview.modules.notification.vo.NotificationVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final int NOT_DELETED = 0;

    private final NotificationMapper notificationMapper;
    private final CacheService cacheService;

    public NotificationServiceImpl(NotificationMapper notificationMapper, CacheService cacheService) {
        this.notificationMapper = notificationMapper;
        this.cacheService = cacheService;
    }

    @Override
    public void createNotification(Long userId, String type, String title, String content, String bizType, Long bizId) {
        if (userId == null) {
            return;
        }
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setBizType(bizType);
        notification.setBizId(bizId);
        notification.setIsDeleted(NOT_DELETED);
        notificationMapper.insert(notification);
        cacheService.delete(CacheKeys.notificationUnread(userId));
    }

    @Override
    public List<NotificationVO> queryMyNotifications() {
        return List.of();
    }

    @Override
    public Long queryUnreadCount() {
        return 0L;
    }

    @Override
    public void markRead(Long notificationId) {
    }
}
