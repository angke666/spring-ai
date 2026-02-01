package com.angke.ai.admin.controller;

import com.angke.ai.admin.service.SessionService;
import com.angke.ai.common.dto.Result;
import com.angke.ai.common.dto.SessionDTO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 会话管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;

    /**
     * 创建新会话
     */
    @PostMapping
    public Result<SessionDTO> createSession(
            @RequestBody(required = false) Map<String, String> body,
            HttpServletRequest request) {
        try {
            Long userId = getUserId(request);
            String roleCode = body != null ? body.get("roleCode") : null;
            SessionDTO session = sessionService.createSession(userId, roleCode);
            return Result.success(session);
        } catch (Exception e) {
            log.error("创建会话失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户会话列表
     */
    @GetMapping
    public Result<List<SessionDTO>> getUserSessions(HttpServletRequest request) {
        try {
            Long userId = getUserId(request);
            List<SessionDTO> sessions = sessionService.getUserSessions(userId);
            return Result.success(sessions);
        } catch (Exception e) {
            log.error("获取会话列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取会话详情（含消息）
     */
    @GetMapping("/{sessionId}")
    public Result<SessionDTO> getSessionDetail(
            @PathVariable String sessionId,
            HttpServletRequest request) {
        try {
            Long userId = getUserId(request);
            SessionDTO session = sessionService.getSessionDetail(sessionId, userId);
            return Result.success(session);
        } catch (Exception e) {
            log.error("获取会话详情失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新会话标题
     */
    @PutMapping("/{sessionId}/title")
    public Result<Void> updateSessionTitle(
            @PathVariable String sessionId,
            @RequestBody Map<String, String> body,
            HttpServletRequest request) {
        try {
            Long userId = getUserId(request);
            String title = body.get("title");
            sessionService.updateSessionTitle(sessionId, title, userId);
            return Result.success();
        } catch (Exception e) {
            log.error("更新会话标题失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除会话
     */
    @DeleteMapping("/{sessionId}")
    public Result<Void> deleteSession(
            @PathVariable String sessionId,
            HttpServletRequest request) {
        try {
            Long userId = getUserId(request);
            sessionService.deleteSession(sessionId, userId);
            return Result.success();
        } catch (Exception e) {
            log.error("删除会话失败", e);
            return Result.error(e.getMessage());
        }
    }

    private Long getUserId(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            throw new RuntimeException("请先登录");
        }
        return userId;
    }
}
