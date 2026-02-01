package com.angke.ai.common.repository;

import com.angke.ai.common.entity.AiRolePrompt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 角色提示词Repository
 */
@Repository
public interface AiRolePromptRepository extends JpaRepository<AiRolePrompt, Integer> {

    List<AiRolePrompt> findByRoleIdAndStatus(Integer roleId, Integer status);

    Optional<AiRolePrompt> findByRoleIdAndPromptTypeAndStatus(Integer roleId, String promptType, Integer status);

    List<AiRolePrompt> findByRoleId(Integer roleId);
}
