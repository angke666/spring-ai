package com.angke.ai.common.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 大模型配置实体
 */
@Data
@Entity
@Table(name = "ai_model_config", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"provider_id", "model_code"})
})
public class AiModelConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 关联的模型提供商
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "provider_id", nullable = false)
    private AiModelProvider provider;

    /**
     * 模型代码: gpt-4o/deepseek-chat/qwen-turbo等
     */
    @Column(name = "model_code", nullable = false, length = 100)
    private String modelCode;

    /**
     * 模型显示名称
     */
    @Column(name = "model_name", nullable = false, length = 200)
    private String modelName;

    /**
     * 模型描述
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * API密钥(明文存储)
     */
    @Column(name = "api_key", length = 500)
    private String apiKey;

    /**
     * 上下文窗口大小(tokens)
     */
    @Column(name = "context_length")
    private Integer contextLength = 4096;

    /**
     * 最大输出token数
     */
    @Column(name = "max_tokens")
    private Integer maxTokens = 2048;

    /**
     * 温度参数(0.0-2.0)
     */
    @Column(precision = 3, scale = 2)
    private BigDecimal temperature = new BigDecimal("0.70");

    /**
     * Top-p采样参数(0.0-1.0)
     */
    @Column(name = "top_p", precision = 3, scale = 2)
    private BigDecimal topP = new BigDecimal("1.00");

    /**
     * 额外配置参数(JSON格式)
     */
    @Column(name = "extra_config", columnDefinition = "JSONB")
    private String extraConfig;

    /**
     * 是否为默认模型
     */
    @Column(name = "is_default")
    private Boolean isDefault = false;

    /**
     * 排序号
     */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    /**
     * 状态: 1启用 0禁用
     */
    private Integer status = 1;

    /**
     * 健康状态: healthy/unhealthy/unknown
     */
    @Column(name = "health_status", length = 20)
    private String healthStatus = "unknown";

    /**
     * 最后健康检查时间
     */
    @Column(name = "last_health_check")
    private LocalDateTime lastHealthCheck;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
