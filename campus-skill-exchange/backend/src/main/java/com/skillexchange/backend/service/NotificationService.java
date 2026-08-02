package com.skillexchange.backend.service;

import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.notification.NotificationResponse;
import com.skillexchange.backend.entity.enums.NotificationType;
import org.springframework.data.domain.Pageable;

public interface NotificationService {

    void notify(Long userId, String title, String message, NotificationType type, String linkUrl);

    PageResponse<NotificationResponse> listForUser(Long userId, boolean unreadOnly, Pageable pageable);

    long countUnread(Long userId);

    void markAllAsRead(Long userId);

    void markAsRead(Long userId, Long notificationId);
}
