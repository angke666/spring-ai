package com.angke.ai.common.repository;

import com.angke.ai.common.entity.AiRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 角色Repository
 */
@Repository
public interface AiRoleRepository extends JpaRepository<AiRole, Integer> {

    Optional<AiRole> findByCode(String code);

    List<AiRole> findByStatusOrderBySortOrderAsc(Integer status);
}
