package com.skillexchange.backend.mapper;

import com.skillexchange.backend.dto.chat.ChatMessageResponse;
import com.skillexchange.backend.entity.ChatMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ChatMessageMapper {

    @Mapping(target = "senderId", source = "sender.id")
    @Mapping(target = "senderName", source = "sender.fullName")
    @Mapping(target = "receiverId", source = "receiver.id")
    @Mapping(target = "receiverName", source = "receiver.fullName")
    @Mapping(target = "sessionId", source = "session.id")
    ChatMessageResponse toResponse(ChatMessage chatMessage);
}
