package com.angke.ai.common.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 全局规则实体
 */
@Data
@Entity
@Table(name = "ai_rule")
public class AiRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 规则编码
     */
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    /**
     * 规则名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 规则内容
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /**
     * 规则类型: global/role_specific
     */
    @Column(name = "rule_type", length = 50)
    private String ruleType;

    /**
     * 适用角色ID列表，逗号分隔，空表示全部
     */
    @Column(name = "apply_to_roles", columnDefinition = "TEXT")
    private String applyToRoles;

    /**
     * 优先级
     */
    private Integer priority = 0;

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
