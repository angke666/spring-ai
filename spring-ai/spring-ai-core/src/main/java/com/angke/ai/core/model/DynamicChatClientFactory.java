package com.angke.ai.core.model;

import com.angke.ai.common.entity.AiModelConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.ai.deepseek.api.DeepSeekApi;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 动态ChatClient工厂
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DynamicChatClientFactory {

    /**
     * 缓存已创建的ChatClient
     */
    private final Map<Integer, ChatClient> clientCache = new ConcurrentHashMap<>();

    /**
     * 根据模型配置获取或创建ChatClient
     */
    public ChatClient getChatClient(AiModelConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("无法获取模型配置，请检查模型列表");
        }

        return clientCache.computeIfAbsent(config.getId(), id -> createChatClient(config));
    }

    /**
     * 根据配置创建ChatClient
     */
    private ChatClient createChatClient(AiModelConfig config) {
        String providerType = config.getProvider().getProviderType();
        
        log.info("创建ChatClient: provider={}, model={}", providerType, config.getModelCode());

        return switch (providerType.toLowerCase()) {
            case "openai" -> createOpenAiCompatibleClient(config);
            case "ollama" -> createOllamaClient(config);
            default -> throw new RuntimeException("不支持的模型提供商类型: " + providerType);
        };
    }

    /**
     * 创建OpenAI兼容的ChatClient
     */
    private ChatClient createOpenAiCompatibleClient(AiModelConfig config) {
        String baseUrl = config.getProvider().getBaseUrl();
        String apiKey = config.getApiKey();
        
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new RuntimeException("模型 " + config.getModelName() + " 的API Key未配置");
        }

        try {
            DeepSeekApi api = DeepSeekApi.builder()
                    .apiKey(apiKey)
                    .baseUrl(baseUrl)
                    .build();

            DeepSeekChatOptions options = DeepSeekChatOptions.builder()
                    .model(config.getModelCode())
                    .temperature(config.getTemperature() != null ? config.getTemperature().doubleValue() : 0.7)
                    .maxTokens(config.getMaxTokens() != null ? config.getMaxTokens() : 2048)
                    .topP(config.getTopP() != null ? config.getTopP().doubleValue() : 1.0)
                    .build();

            DeepSeekChatModel chatModel = DeepSeekChatModel.builder()
                    .deepSeekApi(api)
                    .defaultOptions(options)
                    .build();

            return ChatClient.builder(chatModel)
                    .defaultSystem("你是一个专业的智能客服助手，请用友好、专业的语气回答用户的问题。")
                    .build();
        } catch (Exception e) {
            log.error("创建OpenAI兼容ChatClient失败: {}", e.getMessage());
            throw new RuntimeException("创建模型实例失败: " + e.getMessage());
        }
    }

    /**
     * 创建Ollama本地模型的ChatClient
     */
    private ChatClient createOllamaClient(AiModelConfig config) {
        throw new RuntimeException("Ollama模型暂不支持，请联系管理员配置");
    }

    /**
     * 清除指定模型的缓存
     */
    public void evictCache(Integer modelId) {
        clientCache.remove(modelId);
        log.debug("清除模型缓存: id={}", modelId);
    }

    /**
     * 清除所有缓存
     */
    public void evictAllCache() {
        clientCache.clear();
        log.info("清除所有模型缓存");
    }
}
