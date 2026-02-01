package com.angke.ai.core.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * 聊天编排服务 - 智能检索和上下文组装（简化版）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatOrchestrationService {

    private final PromptService promptService;

    /**
     * 处理用户消息
     */
    public String processMessage(String roleCode, String userMessage, ChatClient clientToUse) {
        log.info("处理消息 - roleCode: {}, message: {}", roleCode, userMessage);

        // 获取系统提示词
        String systemPrompt = promptService.getSystemPrompt(roleCode);
        log.info("系统提示词长度: {} 字符", systemPrompt.length());

        // 调用LLM
        String response;
        if (systemPrompt != null && !systemPrompt.isEmpty()) {
            response = clientToUse.prompt()
                    .system(systemPrompt)
                    .user(userMessage)
                    .call()
                    .content();
        } else {
            response = clientToUse.prompt()
                    .user(userMessage)
                    .call()
                    .content();
        }

        log.info("响应生成完成，长度: {}", response != null ? response.length() : 0);
        return response;
    }
}
