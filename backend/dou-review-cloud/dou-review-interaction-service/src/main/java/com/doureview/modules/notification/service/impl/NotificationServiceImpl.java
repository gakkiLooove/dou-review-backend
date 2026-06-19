package com.doureview.modules.notification.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.doureview.common.cache.CacheKeys;
import com.doureview.common.cache.CacheService;
import com.doureview.common.constants.ErrorCode;
import com.doureview.common.exception.BizException;
import com.doureview.common.util.SecurityUtil;
import com.doureview.modules.notification.entity.Notification;
import com.doureview.modules.notification.entity.NotificationRead;
import com.doureview.modules.notification.mapper.NotificationMapper;
import com.doureview.modules.notification.mapper.NotificationReadMapper;
import com.doureview.modules.notification.service.NotificationService;
import com.doureview.modules.notification.vo.NotificationVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final int NOT_DELETED = 0;
    private static final int DELETED = 1;

    private final NotificationMapper notificationMapper;
    private final NotificationReadMapper notificationReadMapper;
    private final CacheService cacheService;

    public NotificationServiceImpl(NotificationMapper notificationMapper,
                                   NotificationReadMapper notificationReadMapper,
                                   CacheService cacheService) {
        this.notificationMapper = notificationMapper;
        this.notificationReadMapper = notificationReadMapper;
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
        Long userId = SecurityUtil.currentUserId();
        List<Notification> notifications = notificationMapper.selectList(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsDeleted, NOT_DELETED)
                .orderByDesc(Notification::getCreatedAt)
                .orderByDesc(Notification::getId));
        if (notifications.isEmpty()) {
            return List.of();
        }
        Set<Long> readIds = notificationReadMapper.selectList(new LambdaQueryWrapper<NotificationRead>()
                        .eq(NotificationRead::getUserId, userId)
                        .in(NotificationRead::getNotificationId, notifications.stream().map(Notification::getId).toList()))
                .stream()
                .map(NotificationRead::getNotificationId)
                .collect(Collectors.toSet());
        return notifications.stream()
                .map(item -> new NotificationVO(
                        item.getId(),
                        item.getType(),
                        item.getTitle(),
                        item.getContent(),
                        item.getBizType(),
                        item.getBizId(),
                        readIds.contains(item.getId()),
                        item.getCreatedAt()
                ))
                .toList();
    }

    @Override
    public Long queryUnreadCount() {
        Long userId = SecurityUtil.currentUserId();
        return cacheService.getOrLoad(CacheKeys.notificationUnread(userId), Long.class, Duration.ofMinutes(2),
                () -> queryMyNotifications().stream().filter(item -> !Boolean.TRUE.equals(item.read())).count());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markRead(Long notificationId) {
        Long userId = SecurityUtil.currentUserId();
        Notification notification = notificationMapper.selectOne(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getId, notificationId)
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsDeleted, NOT_DELETED));
        if (notification == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "Notification not found");
        }
        NotificationRead existed = notificationReadMapper.selectOne(new LambdaQueryWrapper<NotificationRead>()
                .eq(NotificationRead::getNotificationId, notificationId)
                .eq(NotificationRead::getUserId, userId));
        if (existed != null) {
            return;
        }
        NotificationRead read = new NotificationRead();
        read.setNotificationId(notificationId);
        read.setUserId(userId);
        read.setReadTime(LocalDateTime.now());
        notificationReadMapper.insert(read);
        cacheService.delete(CacheKeys.notificationUnread(userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRead(Long notificationId) {
        Long userId = SecurityUtil.currentUserId();
        Notification notification = notificationMapper.selectOne(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getId, notificationId)
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsDeleted, NOT_DELETED));
        if (notification == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "Notification not found");
        }
        NotificationRead read = notificationReadMapper.selectOne(new LambdaQueryWrapper<NotificationRead>()
                .eq(NotificationRead::getNotificationId, notificationId)
                .eq(NotificationRead::getUserId, userId));
        if (read == null) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Unread notification cannot be deleted");
        }
        notification.setIsDeleted(DELETED);
        notificationMapper.updateById(notification);
        cacheService.delete(CacheKeys.notificationUnread(userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteAllRead() {
        Long userId = SecurityUtil.currentUserId();
        List<Long> readIds = notificationReadMapper.selectList(new LambdaQueryWrapper<NotificationRead>()
                        .eq(NotificationRead::getUserId, userId))
                .stream()
                .map(NotificationRead::getNotificationId)
                .toList();
        if (readIds.isEmpty()) {
            return 0;
        }
        int updated = notificationMapper.update(null, new LambdaUpdateWrapper<Notification>()
                .set(Notification::getIsDeleted, DELETED)
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsDeleted, NOT_DELETED)
                .in(Notification::getId, readIds));
        cacheService.delete(CacheKeys.notificationUnread(userId));
        return updated;
    }
}
