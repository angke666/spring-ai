package com.angke.ai.common.dto;

import lombok.Data;

/**
 * 聊天请求DTO
 */
@Data
public class ChatRequest {

    /**
     * 会话ID（必填）
     */
    private String sessionId;

    /**
     * 用户消息
     */
    private String message;
    
    /**
     * 角色ID（优先使用）
     */
    private Integer roleId;
    
    /**
     * 角色编码（roleId不存在时使用）
     * 如：sql_expert(SQL专家)、customer_service(客服助手) 等
     */
    private String roleCode;
    
    /**
     * 指定使用的模型ID（可选）
     */
    private Integer modelId;
    
    /**
     * 提示词类型/身份类型（兼容旧接口，等同于roleCode）
     * @deprecated 请使用roleCode
     */
    @Deprecated
    private String promptType;
    
    /**
     * 医院ID（可选，用于多医院场景）
     */
    private Integer hospitalId;
    
    /**
     * 获取有效的角色编码
     */
    public String getEffectiveRoleCode() {
        if (roleCode != null && !roleCode.isEmpty()) {
            return roleCode;
        }
        return promptType;
    }
}
