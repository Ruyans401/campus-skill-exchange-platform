package com.skillexchange.backend.service.impl;

import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.notification.NotificationResponse;
import com.skillexchange.backend.entity.Notification;
import com.skillexchange.backend.entity.User;
import com.skillexchange.backend.entity.enums.NotificationType;
import com.skillexchange.backend.exception.ResourceNotFoundException;
import com.skillexchange.backend.exception.UnauthorizedActionException;
import com.skillexchange.backend.mapper.NotificationMapper;
import com.skillexchange.backend.repository.NotificationRepository;
import com.skillexchange.backend.repository.UserRepository;
import com.skillexchange.backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationMapper notificationMapper;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional
    public void notify(Long userId, String title, String message, NotificationType type, String linkUrl) {
        User user = userRepository.getReferenceById(userId);
        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .linkUrl(linkUrl)
                .read(false)
                .build();
        notification = notificationRepository.save(notification);

        // Push live to the user's private WebSocket queue, in addition to persisting it.
        messagingTemplate.convertAndSendToUser(
                String.valueOf(userId), "/queue/notifications", notificationMapper.toResponse(notification));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> listForUser(Long userId, boolean unreadOnly, Pageable pageable) {
        Page<Notification> page = unreadOnly
                ? notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId, pageable)
                : notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return PageResponse.from(page.map(notificationMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnread(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsReadForUser(userId);
    }

    @Override
    @Transactional
    public void markAsRead(Long userId, Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));
        if (!notification.getUser().getId().equals(userId)) {
            throw new UnauthorizedActionException("You cannot modify another user's notification");
        }
        notification.setRead(true);
        notificationRepository.save(notification);
    }
}
