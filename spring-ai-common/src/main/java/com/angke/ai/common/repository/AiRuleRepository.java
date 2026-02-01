package com.angke.ai.common.repository;

import com.angke.ai.common.entity.AiRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 规则Repository
 */
@Repository
public interface AiRuleRepository extends JpaRepository<AiRule, Integer> {

    Optional<AiRule> findByCode(String code);

    List<AiRule> findByStatusOrderByPriorityDesc(Integer status);

    List<AiRule> findByRuleTypeAndStatusOrderByPriorityDesc(String ruleType, Integer status);
}
