package com.loan.engine.dto.audit;

import com.loan.engine.audit.AuditAction;
import com.loan.engine.entity.ApplicationAuditLog;
import com.loan.engine.entity.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponse {

    private Long id;
    private Long loanApplicationId;
    private AuditAction action;
    private ApplicationStatus oldStatus;
    private ApplicationStatus newStatus;
    private String performedBy;
    private String details;
    private LocalDateTime createdAt;

    public static AuditLogResponse fromEntity(ApplicationAuditLog log) {
        return AuditLogResponse.builder()
                .id(log.getId())
                .loanApplicationId(log.getLoanApplicationId())
                .action(log.getAction())
                .oldStatus(log.getOldStatus())
                .newStatus(log.getNewStatus())
                .performedBy(log.getPerformedBy())
                .details(log.getDetails())
                .createdAt(log.getCreatedAt())
                .build();
    }
}
