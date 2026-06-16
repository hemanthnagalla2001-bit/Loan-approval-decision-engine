package com.loan.engine.repository;

import com.loan.engine.entity.RiskEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RiskEvaluationRepository extends JpaRepository<RiskEvaluation, Long> {

    List<RiskEvaluation> findByLoanApplicationIdOrderByEvaluatedAtDesc(Long loanApplicationId);

    Optional<RiskEvaluation> findFirstByLoanApplicationIdOrderByEvaluatedAtDesc(Long loanApplicationId);
}
