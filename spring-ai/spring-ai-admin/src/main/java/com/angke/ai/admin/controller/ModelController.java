package com.angke.ai.admin.controller;

import com.angke.ai.common.dto.Result;
import com.angke.ai.common.entity.AiModelConfig;
import com.angke.ai.core.model.ModelConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 模型API控制器（前台用）
 */
@RestController
@RequestMapping("/api/models")
@RequiredArgsConstructor
public class ModelController {

    private final ModelConfigService modelConfigService;

    /**
     * 获取可用模型列表
     */
    @GetMapping("/available")
    public Result<List<Map<String, Object>>> getAvailableModels() {
        List<AiModelConfig> models = modelConfigService.getAllEnabledModels();
        List<Map<String, Object>> result = models.stream()
                .map(model -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", model.getId());
                    map.put("modelName", model.getModelName());
                    map.put("providerName", model.getProvider() != null ? model.getProvider().getName() : "未知");
                    map.put("healthStatus", model.getHealthStatus());
                    map.put("isDefault", model.getIsDefault());
                    return map;
                })
                .collect(Collectors.toList());
        return Result.success(result);
    }
}
