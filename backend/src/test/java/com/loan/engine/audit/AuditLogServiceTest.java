package com.loan.engine.audit;

import com.loan.engine.dto.audit.AuditLogResponse;
import com.loan.engine.entity.ApplicationAuditLog;
import com.loan.engine.entity.ApplicationStatus;
import com.loan.engine.repository.ApplicationAuditLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceTest {

    @Mock
    private ApplicationAuditLogRepository auditLogRepository;

    @InjectMocks
    private AuditLogService auditLogService;

    @Test
    void persistsAuditLogWithAllSuppliedDetails() {
        auditLogService.log(10L, AuditAction.APPROVED, ApplicationStatus.UNDER_REVIEW,
                ApplicationStatus.APPROVED, "officer@loanengine.com", "Approved after evaluation");

        ArgumentCaptor<ApplicationAuditLog> captor = ArgumentCaptor.forClass(ApplicationAuditLog.class);
        verify(auditLogRepository).save(captor.capture());

        ApplicationAuditLog saved = captor.getValue();
        assertThat(saved.getLoanApplicationId()).isEqualTo(10L);
        assertThat(saved.getAction()).isEqualTo(AuditAction.APPROVED);
        assertThat(saved.getOldStatus()).isEqualTo(ApplicationStatus.UNDER_REVIEW);
        assertThat(saved.getNewStatus()).isEqualTo(ApplicationStatus.APPROVED);
        assertThat(saved.getPerformedBy()).isEqualTo("officer@loanengine.com");
        assertThat(saved.getDetails()).isEqualTo("Approved after evaluation");
    }

    @Test
    void returnsLogsForSpecificApplication() {
        Pageable pageable = PageRequest.of(0, 10);
        ApplicationAuditLog entry = ApplicationAuditLog.builder()
                .id(1L)
                .loanApplicationId(10L)
                .action(AuditAction.CREATED)
                .newStatus(ApplicationStatus.SUBMITTED)
                .performedBy("applicant@example.com")
                .build();
        Page<ApplicationAuditLog> page = new PageImpl<>(List.of(entry), pageable, 1);
        when(auditLogRepository.findByLoanApplicationIdOrderByCreatedAtDesc(10L, pageable)).thenReturn(page);

        Page<AuditLogResponse> result = auditLogService.getLogsByApplication(10L, pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getLoanApplicationId()).isEqualTo(10L);
    }
}
