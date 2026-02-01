package com.angke.ai.core.service;

import com.angke.ai.common.repository.AiRolePromptRepository;
import com.angke.ai.common.repository.AiRoleRepository;
import com.angke.ai.common.repository.AiRuleRepository;
import com.angke.ai.common.entity.AiRole;
import com.angke.ai.common.entity.AiRolePrompt;
import com.angke.ai.common.entity.AiRule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 提示词服务 - 从数据库读取prompt、rule
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PromptService {

    private final AiRoleRepository roleRepository;
    private final AiRolePromptRepository rolePromptRepository;
    private final AiRuleRepository ruleRepository;

    // 默认角色（数据库不可用时的fallback）
    private static final List<AiRole> DEFAULT_ROLES = List.of(
        createDefaultRole(1, "customer_service", "客服助手", "智能客服，回答常见问题", "customer-service"),
        createDefaultRole(2, "sql_expert", "SQL专家", "SQL生成和优化专家", "code"),
        createDefaultRole(3, "medical_assistant", "医疗助手", "医疗数据查询助手", "medical")
    );

    private static final String DEFAULT_SYSTEM_PROMPT = """
        你是一个智能助手，可以帮助用户解答问题。
        请用专业、友好的方式回答用户的问题。
        如果不确定答案，请诚实地告知用户。
        """;

    private static AiRole createDefaultRole(Integer id, String code, String name, String description, String icon) {
        AiRole role = new AiRole();
        role.setId(id);
        role.setCode(code);
        role.setName(name);
        role.setDescription(description);
        role.setIcon(icon);
        role.setStatus(1);
        return role;
    }

    /**
     * 获取可用的角色列表
     */
    public List<AiRole> getAvailableRoles() {
        try {
            List<AiRole> roles = roleRepository.findByStatusOrderBySortOrderAsc(1);
            return roles.isEmpty() ? DEFAULT_ROLES : roles;
        } catch (Exception e) {
            log.warn("数据库不可用，使用默认角色列表: {}", e.getMessage());
            return DEFAULT_ROLES;
        }
    }

    /**
     * 获取可用的prompt类型列表（兼容旧接口）
     */
    public Map<String, String> getAvailablePrompts() {
        Map<String, String> result = new HashMap<>();
        try {
            List<AiRole> roles = roleRepository.findByStatusOrderBySortOrderAsc(1);
            for (AiRole role : roles) {
                result.put(role.getCode(), role.getName());
            }
        } catch (Exception e) {
            log.warn("数据库不可用，使用默认角色: {}", e.getMessage());
            for (AiRole role : DEFAULT_ROLES) {
                result.put(role.getCode(), role.getName());
            }
        }
        return result;
    }

    /**
     * 根据角色编码获取角色
     */
    public Optional<AiRole> getRoleByCode(String code) {
        try {
            return roleRepository.findByCode(code);
        } catch (Exception e) {
            log.warn("数据库不可用，从默认角色查找: {}", e.getMessage());
            return DEFAULT_ROLES.stream().filter(r -> r.getCode().equals(code)).findFirst();
        }
    }

    /**
     * 获取全局规则
     */
    public String getGlobalRules() {
        try {
            List<AiRule> rules = ruleRepository.findByStatusOrderByPriorityDesc(1);
            if (rules.isEmpty()) {
                return "";
            }
            
            StringBuilder sb = new StringBuilder();
            for (AiRule rule : rules) {
                sb.append("## ").append(rule.getName()).append("\n");
                sb.append(rule.getContent()).append("\n\n");
            }
            return sb.toString();
        } catch (Exception e) {
            log.warn("数据库不可用，返回空规则: {}", e.getMessage());
            return "";
        }
    }

    /**
     * 根据角色编码获取系统提示词
     */
    public String getSystemPrompt(String roleCode) {
        try {
            Optional<AiRole> roleOpt = roleRepository.findByCode(roleCode);
            if (roleOpt.isEmpty()) {
                log.warn("角色不存在: {}", roleCode);
                return DEFAULT_SYSTEM_PROMPT;
            }
            return getSystemPromptByRoleId(roleOpt.get().getId());
        } catch (Exception e) {
            log.warn("数据库不可用，使用默认提示词: {}", e.getMessage());
            return DEFAULT_SYSTEM_PROMPT;
        }
    }

    /**
     * 根据角色ID获取系统提示词
     */
    public String getSystemPromptByRoleId(Integer roleId) {
        try {
            StringBuilder systemPrompt = new StringBuilder();

            // 1. 添加全局规则
            String globalRules = getGlobalRules();
            if (!globalRules.isEmpty()) {
                systemPrompt.append("# 全局规则\n\n");
                systemPrompt.append(globalRules);
                systemPrompt.append("\n");
            }

            // 2. 添加角色提示词
            Optional<AiRolePrompt> promptOpt = rolePromptRepository
                .findByRoleIdAndPromptTypeAndStatus(roleId, "system", 1);
            if (promptOpt.isPresent()) {
                systemPrompt.append("# 角色提示词\n\n");
                systemPrompt.append(promptOpt.get().getContent());
                systemPrompt.append("\n\n");
            }

            String result = systemPrompt.toString();
            return result.isEmpty() ? DEFAULT_SYSTEM_PROMPT : result;
        } catch (Exception e) {
            log.warn("数据库不可用，使用默认提示词: {}", e.getMessage());
            return DEFAULT_SYSTEM_PROMPT;
        }
    }

    /**
     * 获取基础提示词
     */
    public String getBasePrompt(String roleCode) {
        return getSystemPrompt(roleCode);
    }

    /**
     * 重新加载（兼容旧接口）
     */
    public void reload() {
        log.info("PromptService数据从数据库实时读取，无需重载");
    }
}
