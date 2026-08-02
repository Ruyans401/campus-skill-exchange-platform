package com.skillexchange.backend.service;

import com.skillexchange.backend.dto.chat.ChatMessageResponse;
import com.skillexchange.backend.dto.chat.SendMessageRequest;
import com.skillexchange.backend.dto.common.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ChatService {

    ChatMessageResponse sendMessage(Long senderId, SendMessageRequest request);

    PageResponse<ChatMessageResponse> getConversation(Long userId, Long otherUserId, Pageable pageable);

    List<Long> getConversationPartnerIds(Long userId);

    long countUnread(Long userId);
}
