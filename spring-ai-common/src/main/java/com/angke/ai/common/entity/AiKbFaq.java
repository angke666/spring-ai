package com.angke.ai.common.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 常见问题知识库实体
 */
@Data
@Entity
@Table(name = "ai_kb_faq")
public class AiKbFaq {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 场景类型ID
     */
    @Column(name = "scene_type_id")
    private Integer sceneTypeId;

    /**
     * 问题
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String question;

    /**
     * 答案
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String answer;

    /**
     * 关键词，逗号分隔
     */
    @Column(columnDefinition = "TEXT")
    private String keywords;

    /**
     * 所属医院ID，NULL表示通用
     */
    @Column(name = "hospital_id")
    private Integer hospitalId;

    /**
     * 查看次数
     */
    @Column(name = "view_count")
    private Integer viewCount = 0;

    /**
     * 有帮助次数
     */
    @Column(name = "helpful_count")
    private Integer helpfulCount = 0;

    /**
     * 状态: 1启用 0禁用
     */
    private Integer status = 1;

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
