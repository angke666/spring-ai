package com.angke.ai.common.repository;

import com.angke.ai.common.entity.AiChatSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 会话Repository
 */
@Repository
public interface AiChatSessionRepository extends JpaRepository<AiChatSession, Integer> {

    Optional<AiChatSession> findBySessionId(String sessionId);

    Page<AiChatSession> findByUserIdAndStatusOrderByLastActiveAtDesc(Long userId, Integer status, Pageable pageable);

    List<AiChatSession> findByUserIdAndStatusOrderByLastActiveAtDesc(Long userId, Integer status);

    @Query("SELECT COUNT(m) FROM AiChatMessage m WHERE m.sessionId = :sessionId")
    Long countMessagesBySessionId(@Param("sessionId") String sessionId);
}
