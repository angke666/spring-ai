package com.angke.ai.common.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 大模型提供商配置实体
 */
@Data
@Entity
@Table(name = "ai_model_provider")
public class AiModelProvider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 提供商编码: openai/deepseek/qwen/zhipu/baidu/ollama
     */
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    /**
     * 提供商名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 提供商描述
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Spring AI提供商类型: openai/ollama等
     */
    @Column(name = "provider_type", nullable = false, length = 50)
    private String providerType;

    /**
     * API基础URL
     */
    @Column(name = "base_url", length = 500)
    private String baseUrl;

    /**
     * 是否支持流式输出
     */
    @Column(name = "support_stream")
    private Boolean supportStream = true;

    /**
     * 是否支持函数调用/工具调用
     */
    @Column(name = "support_function_call")
    private Boolean supportFunctionCall = false;

    /**
     * 排序号
     */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    /**
     * 状态: 1启用 0禁用
     */
    private Integer status = 1;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 关联的模型配置列表
     */
    @OneToMany(mappedBy = "provider", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<AiModelConfig> models;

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
