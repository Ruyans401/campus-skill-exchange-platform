package com.skillexchange.backend.controller;

import com.skillexchange.backend.dto.chat.ChatMessageResponse;
import com.skillexchange.backend.dto.chat.SendMessageRequest;
import com.skillexchange.backend.dto.common.ApiResponse;
import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.security.CurrentUserId;
import com.skillexchange.backend.security.UserPrincipal;
import com.skillexchange.backend.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/send")
    public ResponseEntity<ApiResponse<ChatMessageResponse>> send(
            @CurrentUserId Long userId, @Valid @RequestBody SendMessageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(chatService.sendMessage(userId, request)));
    }

    @GetMapping("/conversation/{otherUserId}")
    public ResponseEntity<ApiResponse<PageResponse<ChatMessageResponse>>> conversation(
            @CurrentUserId Long userId, @PathVariable Long otherUserId, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(chatService.getConversation(userId, otherUserId, pageable)));
    }

    @GetMapping("/partners")
    public ResponseEntity<ApiResponse<List<Long>>> partners(@CurrentUserId Long userId) {
        return ResponseEntity.ok(ApiResponse.success(chatService.getConversationPartnerIds(userId)));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> unreadCount(@CurrentUserId Long userId) {
        return ResponseEntity.ok(ApiResponse.success(chatService.countUnread(userId)));
    }

    /**
     * Live send over STOMP: client publishes to /app/chat.send and this persists
     * + relays the message to the receiver's private queue via ChatService.
     */
    @MessageMapping("/chat.send")
    public void sendViaSocket(@Payload SendMessageRequest request, @AuthenticationPrincipal UserPrincipal principal) {
        chatService.sendMessage(principal.getId(), request);
    }
}
