package com.loan.engine.repository;

import com.loan.engine.entity.ApplicationStatus;
import com.loan.engine.entity.LoanApplication;
import com.loan.engine.entity.RiskGrade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {

    Optional<LoanApplication> findByApplicationNumber(String applicationNumber);

    List<LoanApplication> findByEmailIgnoreCase(String email);

    boolean existsByApplicationNumber(String applicationNumber);

    long countByStatus(ApplicationStatus status);

    long countByRiskGrade(RiskGrade riskGrade);

    List<LoanApplication> findTop10ByOrderByCreatedAtDesc();

    @org.springframework.data.jpa.repository.Query("select avg(l.loanAmount) from LoanApplication l")
    BigDecimal findAverageLoanAmount();
}
