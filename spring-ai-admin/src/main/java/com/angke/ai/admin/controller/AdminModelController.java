package com.angke.ai.admin.controller;

import com.angke.ai.common.repository.AiModelConfigRepository;
import com.angke.ai.common.repository.AiModelProviderRepository;
import com.angke.ai.common.dto.Result;
import com.angke.ai.common.entity.AiModelConfig;
import com.angke.ai.common.entity.AiModelProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 模型配置管理控制器（后台）
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/models")
@RequiredArgsConstructor
public class AdminModelController {

    private final AiModelConfigRepository modelConfigRepository;
    private final AiModelProviderRepository providerRepository;

    /**
     * 获取模型配置列表
     */
    @GetMapping
    public Result<List<AiModelConfig>> list() {
        return Result.success(modelConfigRepository.findAllEnabledWithProvider());
    }

    /**
     * 获取所有模型（包括禁用的）
     */
    @GetMapping("/all")
    public Result<List<AiModelConfig>> listAll() {
        return Result.success(modelConfigRepository.findAll());
    }

    /**
     * 获取模型详情
     */
    @GetMapping("/{id}")
    public Result<AiModelConfig> get(@PathVariable Integer id) {
        return modelConfigRepository.findById(id)
                .map(Result::success)
                .orElse(Result.error("模型配置不存在"));
    }

    /**
     * 创建模型配置
     */
    @PostMapping
    public Result<AiModelConfig> create(@RequestBody AiModelConfig config) {
        try {
            AiModelConfig saved = modelConfigRepository.save(config);
            return Result.success(saved);
        } catch (Exception e) {
            log.error("创建模型配置失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新模型配置
     */
    @PutMapping("/{id}")
    public Result<AiModelConfig> update(@PathVariable Integer id, @RequestBody AiModelConfig config) {
        try {
            if (!modelConfigRepository.existsById(id)) {
                return Result.error("模型配置不存在");
            }
            config.setId(id);
            AiModelConfig saved = modelConfigRepository.save(config);
            return Result.success(saved);
        } catch (Exception e) {
            log.error("更新模型配置失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除模型配置
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        try {
            modelConfigRepository.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            log.error("删除模型配置失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取提供商列表
     */
    @GetMapping("/providers")
    public Result<List<AiModelProvider>> listProviders() {
        return Result.success(providerRepository.findAll());
    }

    /**
     * 设置默认模型
     */
    @PutMapping("/{id}/set-default")
    public Result<Void> setDefault(@PathVariable Integer id) {
        try {
            // 先取消所有默认
            List<AiModelConfig> configs = modelConfigRepository.findAll();
            configs.forEach(c -> c.setIsDefault(false));
            modelConfigRepository.saveAll(configs);

            // 设置新的默认
            modelConfigRepository.findById(id).ifPresent(c -> {
                c.setIsDefault(true);
                modelConfigRepository.save(c);
            });

            return Result.success();
        } catch (Exception e) {
            log.error("设置默认模型失败", e);
            return Result.error(e.getMessage());
        }
    }
}
