package com.angke.ai.admin.service;

import com.angke.ai.common.repository.AiChatMessageRepository;
import com.angke.ai.common.repository.AiChatSessionRepository;
import com.angke.ai.common.repository.AiRoleRepository;
import com.angke.ai.common.dto.SessionDTO;
import com.angke.ai.common.entity.AiChatMessage;
import com.angke.ai.common.entity.AiChatSession;
import com.angke.ai.common.entity.AiRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 会话管理服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SessionService {

    private final AiChatSessionRepository sessionRepository;
    private final AiChatMessageRepository messageRepository;
    private final AiRoleRepository roleRepository;

    /**
     * 创建新会话
     */
    @Transactional
    public SessionDTO createSession(Long userId, String roleCode) {
        AiChatSession session = new AiChatSession();
        session.setSessionId(UUID.randomUUID().toString());
        session.setUserId(userId);
        session.setTitle("新会话");
        session.setStatus(1);

        // 设置角色ID
        if (roleCode != null) {
            roleRepository.findByCode(roleCode).ifPresent(role -> {
                session.setRoleId(role.getId());
            });
        }

        sessionRepository.save(session);

        log.info("创建新会话: sessionId={}, userId={}", session.getSessionId(), userId);

        return toDTO(session);
    }

    /**
     * 获取用户会话列表
     */
    public List<SessionDTO> getUserSessions(Long userId) {
        List<AiChatSession> sessions = sessionRepository
                .findByUserIdAndStatusOrderByLastActiveAtDesc(userId, 1);

        return sessions.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * 获取会话详情（含消息）
     */
    public SessionDTO getSessionDetail(String sessionId, Long userId) {
        AiChatSession session = sessionRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new RuntimeException("会话不存在"));

        // 验证权限
        if (!session.getUserId().equals(userId)) {
            throw new RuntimeException("无权访问此会话");
        }

        SessionDTO dto = toDTO(session);

        // 加载消息
        List<AiChatMessage> messages = messageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
        dto.setMessages(messages.stream()
                .map(this::toMessageDTO)
                .collect(Collectors.toList()));

        return dto;
    }

    /**
     * 更新会话标题
     */
    @Transactional
    public void updateSessionTitle(String sessionId, String title, Long userId) {
        AiChatSession session = sessionRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new RuntimeException("会话不存在"));

        // 验证权限
        if (!session.getUserId().equals(userId)) {
            throw new RuntimeException("无权修改此会话");
        }

        session.setTitle(title);
        sessionRepository.save(session);

        log.info("更新会话标题: sessionId={}, title={}", sessionId, title);
    }

    /**
     * 删除会话
     */
    @Transactional
    public void deleteSession(String sessionId, Long userId) {
        AiChatSession session = sessionRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new RuntimeException("会话不存在"));

        // 验证权限
        if (!session.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此会话");
        }

        // 删除会话消息
        messageRepository.deleteBySessionId(sessionId);

        // 删除会话
        sessionRepository.delete(session);

        log.info("删除会话: sessionId={}", sessionId);
    }

    /**
     * 保存消息
     */
    @Transactional
    public AiChatMessage saveMessage(String sessionId, String role, String content, Integer tokenCount) {
        AiChatMessage message = new AiChatMessage();
        message.setSessionId(sessionId);
        message.setRole(role);
        message.setContent(content);
        message.setTokenCount(tokenCount);

        messageRepository.save(message);

        // 更新会话的最后活跃时间和标题
        sessionRepository.findBySessionId(sessionId).ifPresent(session -> {
            // 如果是用户的第一条消息，更新标题
            if ("user".equals(role) && "新会话".equals(session.getTitle())) {
                String title = content.length() > 20 ? content.substring(0, 20) + "..." : content;
                session.setTitle(title);
            }
            sessionRepository.save(session);
        });

        return message;
    }

    /**
     * 获取或创建会话
     */
    @Transactional
    public AiChatSession getOrCreateSession(String sessionId, Long userId, String roleCode) {
        if (sessionId != null && !sessionId.isEmpty()) {
            return sessionRepository.findBySessionId(sessionId)
                    .orElseGet(() -> createSessionEntity(userId, roleCode));
        }
        return createSessionEntity(userId, roleCode);
    }

    private AiChatSession createSessionEntity(Long userId, String roleCode) {
        AiChatSession session = new AiChatSession();
        session.setSessionId(UUID.randomUUID().toString());
        session.setUserId(userId);
        session.setTitle("新会话");
        session.setStatus(1);

        if (roleCode != null) {
            roleRepository.findByCode(roleCode).ifPresent(role -> {
                session.setRoleId(role.getId());
            });
        }

        return sessionRepository.save(session);
    }

    private SessionDTO toDTO(AiChatSession session) {
        Long count = messageRepository.countBySessionId(session.getSessionId());
        int messageCount = count != null ? count.intValue() : 0;

        return SessionDTO.builder()
                .sessionId(session.getSessionId())
                .title(session.getTitle())
                .messageCount(messageCount)
                .lastMessageAt(session.getLastActiveAt())
                .createdAt(session.getStartedAt())
                .build();
    }

    private SessionDTO.MessageDTO toMessageDTO(AiChatMessage message) {
        return SessionDTO.MessageDTO.builder()
                .id(message.getId().longValue())
                .role(message.getRole())
                .content(message.getContent())
                .tokenCount(message.getTokenCount())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
