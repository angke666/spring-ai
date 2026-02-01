package com.angke.ai.common.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * SQL模板知识库实体
 */
@Data
@Entity
@Table(name = "ai_kb_sql_template")
public class AiKbSqlTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 场景类型ID
     */
    @Column(name = "scene_type_id")
    private Integer sceneTypeId;

    /**
     * 模板名称
     */
    @Column(nullable = false, length = 200)
    private String name;

    /**
     * 使用场景描述
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * SQL内容
     */
    @Column(name = "sql_content", nullable = false, columnDefinition = "TEXT")
    private String sqlContent;

    /**
     * 数据库类型
     */
    @Column(name = "db_type", length = 20)
    private String dbType = "postgresql";

    /**
     * 涉及的表，逗号分隔
     */
    @Column(name = "tables_involved", columnDefinition = "TEXT")
    private String tablesInvolved;

    /**
     * 所属医院ID
     */
    @Column(name = "hospital_id")
    private Integer hospitalId;

    /**
     * 使用次数
     */
    @Column(name = "usage_count")
    private Integer usageCount = 0;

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
