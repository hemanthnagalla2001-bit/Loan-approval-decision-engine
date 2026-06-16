package com.loan.engine.repository;

import com.loan.engine.entity.ApplicationAuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationAuditLogRepository extends JpaRepository<ApplicationAuditLog, Long> {

    Page<ApplicationAuditLog> findByLoanApplicationIdOrderByCreatedAtDesc(Long loanApplicationId, Pageable pageable);

    Page<ApplicationAuditLog> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
