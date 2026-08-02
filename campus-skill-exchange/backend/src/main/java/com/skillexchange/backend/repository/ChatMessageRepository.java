package com.skillexchange.backend.repository;

import com.skillexchange.backend.entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    @Query("SELECT cm FROM ChatMessage cm WHERE " +
           "(cm.sender.id = :userA AND cm.receiver.id = :userB) OR " +
           "(cm.sender.id = :userB AND cm.receiver.id = :userA) " +
           "ORDER BY cm.createdAt ASC")
    Page<ChatMessage> findConversation(@Param("userA") Long userA,
                                        @Param("userB") Long userB,
                                        Pageable pageable);

    List<ChatMessage> findByReceiverIdAndReadFalse(Long receiverId);

    long countByReceiverIdAndReadFalse(Long receiverId);

    @Query("SELECT DISTINCT CASE WHEN cm.sender.id = :userId THEN cm.receiver.id ELSE cm.sender.id END " +
           "FROM ChatMessage cm WHERE cm.sender.id = :userId OR cm.receiver.id = :userId")
    List<Long> findConversationPartnerIds(@Param("userId") Long userId);
}
