package com.loan.engine.repository;

import com.loan.engine.entity.ApplicationStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationStatusHistoryRepository extends JpaRepository<ApplicationStatusHistory, Long> {

    List<ApplicationStatusHistory> findByLoanApplicationIdOrderByChangedAtAsc(Long loanApplicationId);
}
