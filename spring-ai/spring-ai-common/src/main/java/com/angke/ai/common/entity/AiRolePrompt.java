package com.angke.ai.common.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 角色Prompt模板实体
 */
@Data
@Entity
@Table(name = "ai_role_prompt")
public class AiRolePrompt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 角色ID
     */
    @Column(name = "role_id", nullable = false)
    private Integer roleId;

    /**
     * Prompt类型: system/user/assistant
     */
    @Column(name = "prompt_type", nullable = false, length = 50)
    private String promptType;

    /**
     * Prompt内容
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /**
     * 版本号
     */
    private Integer version = 1;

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
