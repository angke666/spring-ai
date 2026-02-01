package com.angke.ai.common.repository;

import com.angke.ai.common.entity.AiChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 聊天消息Repository
 */
@Repository
public interface AiChatMessageRepository extends JpaRepository<AiChatMessage, Integer> {

    List<AiChatMessage> findBySessionIdOrderByCreatedAtAsc(String sessionId);

    Long countBySessionId(String sessionId);

    void deleteBySessionId(String sessionId);
}
