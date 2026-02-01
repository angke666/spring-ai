package com.angke.ai.common.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 数据库Schema知识库实体
 */
@Data
@Entity
@Table(name = "ai_kb_schema", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"hospital_id", "table_name"})
})
public class AiKbSchema {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 医院ID，NULL表示通用
     */
    @Column(name = "hospital_id")
    private Integer hospitalId;

    /**
     * 数据库类型
     */
    @Column(name = "db_type", length = 20)
    private String dbType = "postgresql";

    /**
     * 表名
     */
    @Column(name = "table_name", nullable = false, length = 100)
    private String tableName;

    /**
     * 表注释
     */
    @Column(name = "table_comment", columnDefinition = "TEXT")
    private String tableComment;

    /**
     * 所属模块: ipm/opm/settle/goods等
     */
    @Column(name = "module_name", length = 50)
    private String moduleName;

    /**
     * DDL定义
     */
    @Column(name = "ddl_content", columnDefinition = "TEXT")
    private String ddlContent;

    /**
     * 列描述JSON
     */
    @Column(name = "column_descriptions", columnDefinition = "TEXT")
    private String columnDescriptions;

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
