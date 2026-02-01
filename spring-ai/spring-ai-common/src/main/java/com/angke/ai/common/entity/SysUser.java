package com.angke.ai.common.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 系统用户实体
 */
@Data
@Entity
@Table(name = "sys_user")
public class SysUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 用户名
     */
    @Column(nullable = false, unique = true, length = 64)
    private String username;

    /**
     * 密码(BCrypt加密)
     */
    @Column(nullable = false, length = 255)
    private String password;

    /**
     * 昵称
     */
    @Column(length = 64)
    private String nickname;

    /**
     * 角色: admin/user
     */
    @Column(length = 20)
    private String role = "user";

    /**
     * 状态: active/inactive
     */
    @Column(length = 20)
    private String status = "active";

    /**
     * 最后登录时间
     */
    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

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
    
    /**
     * 是否是管理员
     */
    public boolean isAdmin() {
        return "admin".equals(this.role);
    }
}
