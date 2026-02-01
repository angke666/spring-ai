package com.angke.ai.common.repository;

import com.angke.ai.common.entity.AiModelConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 模型配置Repository
 */
@Repository
public interface AiModelConfigRepository extends JpaRepository<AiModelConfig, Integer> {

    /**
     * 查找所有启用的模型配置
     */
    List<AiModelConfig> findByStatusOrderBySortOrderAsc(Integer status);

    /**
     * 查找默认模型
     */
    Optional<AiModelConfig> findByIsDefaultTrueAndStatus(Integer status);

    /**
     * 根据模型代码查找
     */
    Optional<AiModelConfig> findByModelCode(String modelCode);

    /**
     * 查找健康的模型
     */
    List<AiModelConfig> findByStatusAndHealthStatusOrderBySortOrderAsc(Integer status, String healthStatus);

    /**
     * 查找所有启用模型（带Provider信息）
     */
    @Query("SELECT m FROM AiModelConfig m JOIN FETCH m.provider WHERE m.status = 1 ORDER BY m.sortOrder")
    List<AiModelConfig> findAllEnabledWithProvider();
}
