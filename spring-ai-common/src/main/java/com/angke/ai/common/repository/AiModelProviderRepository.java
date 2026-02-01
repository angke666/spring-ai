package com.angke.ai.common.repository;

import com.angke.ai.common.entity.AiModelProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 模型提供商Repository
 */
@Repository
public interface AiModelProviderRepository extends JpaRepository<AiModelProvider, Integer> {

    Optional<AiModelProvider> findByCode(String code);

    List<AiModelProvider> findByStatusOrderBySortOrderAsc(Integer status);
}
