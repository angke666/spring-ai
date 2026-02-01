package com.angke.ai.core.model;

import com.angke.ai.common.repository.AiModelConfigRepository;
import com.angke.ai.common.repository.AiModelProviderRepository;
import com.angke.ai.common.entity.AiModelConfig;
import com.angke.ai.common.entity.AiModelProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 模型配置服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ModelConfigService {

    private final AiModelConfigRepository modelConfigRepository;
    private final AiModelProviderRepository modelProviderRepository;

    /**
     * 获取所有启用的模型配置
     */
    public List<AiModelConfig> getAllEnabledModels() {
        return modelConfigRepository.findByStatusOrderBySortOrderAsc(1);
    }

    /**
     * 获取所有可用的模型配置（启用且健康）
     */
    public List<AiModelConfig> getAvailableModels() {
        return modelConfigRepository.findByStatusAndHealthStatusOrderBySortOrderAsc(1, "healthy");
    }

    /**
     * 获取所有模型配置
     */
    public List<AiModelConfig> getAllModels() {
        return modelConfigRepository.findAll();
    }

    /**
     * 根据ID获取模型配置
     */
    public Optional<AiModelConfig> getModelById(Integer id) {
        return modelConfigRepository.findById(id);
    }

    /**
     * 获取默认模型
     */
    public Optional<AiModelConfig> getDefaultModel() {
        return modelConfigRepository.findByIsDefaultTrueAndStatus(1);
    }

    /**
     * 自动选择最佳模型
     */
    public Optional<AiModelConfig> autoSelectModel() {
        // 优先使用默认模型
        Optional<AiModelConfig> defaultModel = getDefaultModel();
        if (defaultModel.isPresent() && "healthy".equals(defaultModel.get().getHealthStatus())) {
            return defaultModel;
        }

        // 否则选择第一个可用模型
        List<AiModelConfig> availableModels = getAvailableModels();
        if (!availableModels.isEmpty()) {
            return Optional.of(availableModels.get(0));
        }

        // 如果没有健康的模型，返回任意一个启用的模型
        List<AiModelConfig> enabledModels = getAllEnabledModels();
        if (!enabledModels.isEmpty()) {
            return Optional.of(enabledModels.get(0));
        }

        return Optional.empty();
    }

    /**
     * 设置默认模型
     */
    @Transactional
    public void setDefaultModel(Integer modelId) {
        // 先取消所有默认
        List<AiModelConfig> configs = modelConfigRepository.findAll();
        configs.forEach(c -> c.setIsDefault(false));
        modelConfigRepository.saveAll(configs);

        // 设置新的默认
        modelConfigRepository.findById(modelId).ifPresent(c -> {
            c.setIsDefault(true);
            modelConfigRepository.save(c);
        });

        log.info("设置默认模型: id={}", modelId);
    }

    /**
     * 更新模型健康状态
     */
    @Transactional
    public void updateHealthStatus(Integer modelId, String healthStatus) {
        modelConfigRepository.findById(modelId).ifPresent(c -> {
            c.setHealthStatus(healthStatus);
            modelConfigRepository.save(c);
        });
        log.debug("更新模型健康状态: id={}, healthStatus={}", modelId, healthStatus);
    }

    /**
     * 获取所有启用的提供商
     */
    public List<AiModelProvider> getAllEnabledProviders() {
        return modelProviderRepository.findByStatusOrderBySortOrderAsc(1);
    }

    /**
     * 根据提供商代码获取提供商
     */
    public Optional<AiModelProvider> getProviderByCode(String code) {
        return modelProviderRepository.findByCode(code);
    }
}
