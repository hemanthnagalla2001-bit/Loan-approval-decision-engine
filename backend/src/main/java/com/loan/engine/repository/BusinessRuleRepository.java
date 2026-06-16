package com.loan.engine.repository;

import com.loan.engine.entity.BusinessRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BusinessRuleRepository extends JpaRepository<BusinessRule, Long> {

    Optional<BusinessRule> findByRuleCode(String ruleCode);

    Optional<BusinessRule> findByRuleCodeAndActiveTrue(String ruleCode);

    boolean existsByRuleCode(String ruleCode);

    List<BusinessRule> findByActiveTrue();
}
