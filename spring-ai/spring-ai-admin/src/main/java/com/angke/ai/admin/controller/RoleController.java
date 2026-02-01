package com.angke.ai.admin.controller;

import com.angke.ai.common.dto.Result;
import com.angke.ai.common.entity.AiRole;
import com.angke.ai.core.model.ModelConfigService;
import com.angke.ai.core.service.PromptService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 角色API控制器（前台用）
 */
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final PromptService promptService;

    /**
     * 获取可用角色列表
     */
    @GetMapping
    public Result<List<Map<String, Object>>> getAvailableRoles() {
        List<AiRole> roles = promptService.getAvailableRoles();
        List<Map<String, Object>> result = roles.stream()
                .map(role -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", role.getId());
                    map.put("code", role.getCode());
                    map.put("name", role.getName());
                    map.put("description", role.getDescription());
                    map.put("icon", role.getIcon());
                    return map;
                })
                .collect(Collectors.toList());
        return Result.success(result);
    }
}
