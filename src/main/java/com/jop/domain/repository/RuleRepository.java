package com.jop.domain.repository;

import com.jop.domain.model.Rule;
import com.jop.domain.model.Rule.RuleStatus;
import com.jop.domain.model.Rule.RuleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RuleRepository extends JpaRepository<Rule, UUID> {

    Optional<Rule> findByCode(String code);

    List<Rule> findByType(RuleType type);

    List<Rule> findByStatus(RuleStatus status);

    @Query("SELECT r FROM Rule r WHERE r.active = true AND r.status = 'ACTIVE'")
    List<Rule> findActiveRules();

    @Query("SELECT r FROM Rule r WHERE :domain MEMBER OF r.domains AND r.active = true")
    List<Rule> findByDomain(@Param("domain") String domain);

    @Query("SELECT r FROM Rule r WHERE r.active = true AND r.status = 'ACTIVE' ORDER BY r.priority DESC")
    List<Rule> findActiveRulesByPriority();

    boolean existsByCode(String code);
}
