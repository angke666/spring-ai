package com.angke.ai.admin.controller;

import com.angke.ai.common.repository.AiRuleRepository;
import com.angke.ai.common.dto.Result;
import com.angke.ai.common.entity.AiRule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 规则管理控制器（后台）
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/rules")
@RequiredArgsConstructor
public class AdminRuleController {

    private final AiRuleRepository ruleRepository;

    /**
     * 获取规则列表
     */
    @GetMapping
    public Result<List<AiRule>> list() {
        return Result.success(ruleRepository.findAll());
    }

    /**
     * 获取规则详情
     */
    @GetMapping("/{id}")
    public Result<AiRule> get(@PathVariable Integer id) {
        return ruleRepository.findById(id)
                .map(Result::success)
                .orElse(Result.error("规则不存在"));
    }

    /**
     * 创建规则
     */
    @PostMapping
    public Result<AiRule> create(@RequestBody AiRule rule) {
        try {
            AiRule saved = ruleRepository.save(rule);
            return Result.success(saved);
        } catch (Exception e) {
            log.error("创建规则失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新规则
     */
    @PutMapping("/{id}")
    public Result<AiRule> update(@PathVariable Integer id, @RequestBody AiRule rule) {
        try {
            if (!ruleRepository.existsById(id)) {
                return Result.error("规则不存在");
            }
            rule.setId(id);
            AiRule saved = ruleRepository.save(rule);
            return Result.success(saved);
        } catch (Exception e) {
            log.error("更新规则失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除规则
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        try {
            ruleRepository.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            log.error("删除规则失败", e);
            return Result.error(e.getMessage());
        }
    }
}
