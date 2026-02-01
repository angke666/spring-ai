package com.angke.ai.common.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户角色/身份实体
 */
@Data
@Entity
@Table(name = "ai_role")
public class AiRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 角色编码: sql_expert, customer_service, medical_assistant
     */
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    /**
     * 角色名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 角色描述
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * 图标
     */
    @Column(length = 50)
    private String icon;

    /**
     * 排序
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
