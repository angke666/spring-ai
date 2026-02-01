package com.angke.ai.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 聊天响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {

    /**
     * 会话ID
     */
    private String sessionId;
    
    /**
     * 消息ID
     */
    private Long messageId;

    /**
     * AI回复内容
     */
    private String content;

    /**
     * 使用的模型
     */
    private String model;

    /**
     * 消耗的token数
     */
    private Integer tokensUsed;

    /**
     * 引用的知识库来源
     */
    private List<KnowledgeSource> sources;

    /**
     * 响应时间
     */
    private LocalDateTime timestamp;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KnowledgeSource {
        private Long documentId;
        private String title;
        private String content;
        private Double score;
    }
}
