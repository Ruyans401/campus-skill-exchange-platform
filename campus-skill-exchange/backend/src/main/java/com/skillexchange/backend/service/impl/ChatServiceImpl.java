package com.skillexchange.backend.service.impl;

import com.skillexchange.backend.dto.chat.ChatMessageResponse;
import com.skillexchange.backend.dto.chat.SendMessageRequest;
import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.entity.ChatMessage;
import com.skillexchange.backend.entity.Session;
import com.skillexchange.backend.entity.User;
import com.skillexchange.backend.entity.enums.NotificationType;
import com.skillexchange.backend.exception.ResourceNotFoundException;
import com.skillexchange.backend.mapper.ChatMessageMapper;
import com.skillexchange.backend.repository.ChatMessageRepository;
import com.skillexchange.backend.repository.SessionRepository;
import com.skillexchange.backend.repository.UserRepository;
import com.skillexchange.backend.service.ChatService;
import com.skillexchange.backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;
    private final ChatMessageMapper chatMessageMapper;
    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public ChatMessageResponse sendMessage(Long senderId, SendMessageRequest request) {
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", senderId));
        User receiver = userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getReceiverId()));

        Session session = null;
        if (request.getSessionId() != null) {
            session = sessionRepository.findById(request.getSessionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Session", "id", request.getSessionId()));
        }

        ChatMessage message = ChatMessage.builder()
                .sender(sender)
                .receiver(receiver)
                .session(session)
                .message(request.getMessage())
                .read(false)
                .build();
        message = chatMessageRepository.save(message);

        ChatMessageResponse response = chatMessageMapper.toResponse(message);

        // Real-time delivery to the receiver's private queue.
        messagingTemplate.convertAndSendToUser(
                String.valueOf(receiver.getId()), "/queue/messages", response);

        notificationService.notify(
                receiver.getId(),
                "New message",
                sender.getFullName() + " sent you a message",
                NotificationType.NEW_MESSAGE,
                "/chat/" + sender.getId()
        );

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ChatMessageResponse> getConversation(Long userId, Long otherUserId, Pageable pageable) {
        Page<ChatMessage> page = chatMessageRepository.findConversation(userId, otherUserId, pageable);
        return PageResponse.from(page.map(chatMessageMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getConversationPartnerIds(Long userId) {
        return chatMessageRepository.findConversationPartnerIds(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnread(Long userId) {
        return chatMessageRepository.countByReceiverIdAndReadFalse(userId);
    }
}
