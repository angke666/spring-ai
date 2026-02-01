package com.angke.ai.admin.controller;

import com.angke.ai.common.repository.AiRoleRepository;
import com.angke.ai.common.repository.AiRolePromptRepository;
import com.angke.ai.common.dto.Result;
import com.angke.ai.common.entity.AiRole;
import com.angke.ai.common.entity.AiRolePrompt;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器（后台）
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/roles")
@RequiredArgsConstructor
public class AdminRoleController {

    private final AiRoleRepository roleRepository;
    private final AiRolePromptRepository rolePromptRepository;

    /**
     * 获取角色列表
     */
    @GetMapping
    public Result<List<AiRole>> list() {
        return Result.success(roleRepository.findAll());
    }

    /**
     * 获取角色详情
     */
    @GetMapping("/{id}")
    public Result<AiRole> get(@PathVariable Integer id) {
        return roleRepository.findById(id)
                .map(Result::success)
                .orElse(Result.error("角色不存在"));
    }

    /**
     * 创建角色
     */
    @PostMapping
    public Result<AiRole> create(@RequestBody AiRole role) {
        try {
            AiRole saved = roleRepository.save(role);
            return Result.success(saved);
        } catch (Exception e) {
            log.error("创建角色失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新角色
     */
    @PutMapping("/{id}")
    public Result<AiRole> update(@PathVariable Integer id, @RequestBody AiRole role) {
        try {
            if (!roleRepository.existsById(id)) {
                return Result.error("角色不存在");
            }
            role.setId(id);
            AiRole saved = roleRepository.save(role);
            return Result.success(saved);
        } catch (Exception e) {
            log.error("更新角色失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        try {
            roleRepository.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            log.error("删除角色失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取角色的Prompt列表
     */
    @GetMapping("/{id}/prompts")
    public Result<List<AiRolePrompt>> getPrompts(@PathVariable Integer id) {
        return Result.success(rolePromptRepository.findByRoleId(id));
    }
}
