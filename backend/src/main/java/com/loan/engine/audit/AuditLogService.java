package com.loan.engine.audit;

import com.loan.engine.dto.audit.AuditLogResponse;
import com.loan.engine.entity.ApplicationAuditLog;
import com.loan.engine.entity.ApplicationStatus;
import com.loan.engine.repository.ApplicationAuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final ApplicationAuditLogRepository auditLogRepository;

    @Transactional
    public void log(Long loanApplicationId, AuditAction action, ApplicationStatus oldStatus,
                     ApplicationStatus newStatus, String performedBy, String details) {
        ApplicationAuditLog log = ApplicationAuditLog.builder()
                .loanApplicationId(loanApplicationId)
                .action(action)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .performedBy(performedBy)
                .details(details)
                .build();
        auditLogRepository.save(log);
    }

    public Page<AuditLogResponse> getAllLogs(Pageable pageable) {
        return auditLogRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(AuditLogResponse::fromEntity);
    }

    public Page<AuditLogResponse> getLogsByApplication(Long applicationId, Pageable pageable) {
        return auditLogRepository.findByLoanApplicationIdOrderByCreatedAtDesc(applicationId, pageable)
                .map(AuditLogResponse::fromEntity);
    }
}
