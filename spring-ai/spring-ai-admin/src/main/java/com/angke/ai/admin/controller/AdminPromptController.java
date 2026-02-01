package com.angke.ai.admin.controller;

import com.angke.ai.common.repository.AiRolePromptRepository;
import com.angke.ai.common.dto.Result;
import com.angke.ai.common.entity.AiRolePrompt;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Prompt管理控制器（后台）
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/prompts")
@RequiredArgsConstructor
public class AdminPromptController {

    private final AiRolePromptRepository promptRepository;

    /**
     * 获取Prompt列表
     */
    @GetMapping
    public Result<List<AiRolePrompt>> list(@RequestParam(required = false) Integer roleId) {
        if (roleId != null) {
            return Result.success(promptRepository.findByRoleId(roleId));
        }
        return Result.success(promptRepository.findAll());
    }

    /**
     * 获取Prompt详情
     */
    @GetMapping("/{id}")
    public Result<AiRolePrompt> get(@PathVariable Integer id) {
        return promptRepository.findById(id)
                .map(Result::success)
                .orElse(Result.error("Prompt不存在"));
    }

    /**
     * 创建Prompt
     */
    @PostMapping
    public Result<AiRolePrompt> create(@RequestBody AiRolePrompt prompt) {
        try {
            AiRolePrompt saved = promptRepository.save(prompt);
            return Result.success(saved);
        } catch (Exception e) {
            log.error("创建Prompt失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新Prompt
     */
    @PutMapping("/{id}")
    public Result<AiRolePrompt> update(@PathVariable Integer id, @RequestBody AiRolePrompt prompt) {
        try {
            if (!promptRepository.existsById(id)) {
                return Result.error("Prompt不存在");
            }
            prompt.setId(id);
            AiRolePrompt saved = promptRepository.save(prompt);
            return Result.success(saved);
        } catch (Exception e) {
            log.error("更新Prompt失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除Prompt
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        try {
            promptRepository.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            log.error("删除Prompt失败", e);
            return Result.error(e.getMessage());
        }
    }
}
