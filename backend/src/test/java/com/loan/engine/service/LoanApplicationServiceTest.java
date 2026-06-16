package com.loan.engine.service;

import com.loan.engine.audit.AuditAction;
import com.loan.engine.audit.AuditLogService;
import com.loan.engine.dto.loan.LoanApplicationRequest;
import com.loan.engine.dto.loan.LoanApplicationResponse;
import com.loan.engine.entity.*;
import com.loan.engine.exception.InvalidApplicationStateException;
import com.loan.engine.exception.UnauthorizedActionException;
import com.loan.engine.repository.ApplicationStatusHistoryRepository;
import com.loan.engine.repository.LoanApplicationRepository;
import com.loan.engine.repository.RiskEvaluationRepository;
import com.loan.engine.rules.DecisionEngine;
import com.loan.engine.rules.DecisionResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanApplicationServiceTest {

    @Mock
    private LoanApplicationRepository loanApplicationRepository;

    @Mock
    private ApplicationStatusHistoryRepository statusHistoryRepository;

    @Mock
    private RiskEvaluationRepository riskEvaluationRepository;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private RiskEvaluationService riskEvaluationService;

    @Mock
    private DecisionEngine decisionEngine;

    @InjectMocks
    private LoanApplicationService loanApplicationService;

    private LoanApplicationRequest buildRequest() {
        LoanApplicationRequest request = new LoanApplicationRequest();
        request.setApplicantName("Test Applicant");
        request.setEmail("applicant@example.com");
        request.setPhone("555-000-0000");
        request.setDateOfBirth(LocalDate.of(1990, 1, 1));
        request.setEmploymentStatus(EmploymentStatus.EMPLOYED);
        request.setAnnualIncome(new BigDecimal("70000"));
        request.setCreditScore(740);
        request.setLoanAmount(new BigDecimal("20000"));
        request.setLoanPurpose(LoanPurpose.PERSONAL);
        request.setLoanTermMonths(36);
        request.setExistingDebt(new BigDecimal("5000"));
        return request;
    }

    private LoanApplication buildApplication(Long id, ApplicationStatus status, String email) {
        return LoanApplication.builder()
                .id(id)
                .applicationNumber("LN-TEST-0001")
                .applicantName("Test Applicant")
                .email(email)
                .phone("555-000-0000")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .employmentStatus(EmploymentStatus.EMPLOYED)
                .annualIncome(new BigDecimal("70000"))
                .creditScore(740)
                .loanAmount(new BigDecimal("20000"))
                .loanPurpose(LoanPurpose.PERSONAL)
                .loanTermMonths(36)
                .existingDebt(new BigDecimal("5000"))
                .status(status)
                .build();
    }

    @BeforeEach
    void setUp() {
        lenient().when(loanApplicationRepository.save(any(LoanApplication.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createApplicationRecordsAuditLogAndStatusHistory() {
        LoanApplicationResponse response = loanApplicationService.createApplication(buildRequest(), "applicant@example.com");

        assertThat(response.getStatus()).isEqualTo(ApplicationStatus.SUBMITTED);
        verify(statusHistoryRepository).save(any());
        verify(auditLogService).log(any(), eq(AuditAction.CREATED), isNull(), eq(ApplicationStatus.SUBMITTED),
                eq("applicant@example.com"), any());
    }

    @Test
    void evaluateApplicationAppliesDecisionAndLogsApproval() {
        LoanApplication application = buildApplication(1L, ApplicationStatus.UNDER_REVIEW, "applicant@example.com");
        when(loanApplicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(decisionEngine.decide(application)).thenReturn(
                new DecisionResult(ApplicationStatus.APPROVED, "Meets automatic approval criteria"));

        LoanApplicationResponse response = loanApplicationService.evaluateApplication(1L, "officer@loanengine.com");

        assertThat(response.getStatus()).isEqualTo(ApplicationStatus.APPROVED);
        verify(riskEvaluationService).evaluate(application);
        verify(statusHistoryRepository).save(any());

        ArgumentCaptor<AuditAction> actionCaptor = ArgumentCaptor.forClass(AuditAction.class);
        verify(auditLogService, times(2)).log(eq(1L), actionCaptor.capture(), any(), any(), any(), any());
        assertThat(actionCaptor.getAllValues()).containsExactly(AuditAction.EVALUATED, AuditAction.APPROVED);
    }

    @Test
    void updateApplicationRejectsWhenStatusIsNotSubmitted() {
        LoanApplication application = buildApplication(1L, ApplicationStatus.UNDER_REVIEW, "applicant@example.com");
        when(loanApplicationRepository.findById(1L)).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> loanApplicationService.updateApplication(1L, buildRequest(), "applicant@example.com", Role.APPLICANT))
                .isInstanceOf(InvalidApplicationStateException.class);
    }

    @Test
    void getApplicationByIdRejectsWhenApplicantDoesNotOwnApplication() {
        LoanApplication application = buildApplication(1L, ApplicationStatus.SUBMITTED, "owner@example.com");
        when(loanApplicationRepository.findById(1L)).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> loanApplicationService.getApplicationById(1L, "someone-else@example.com", Role.APPLICANT))
                .isInstanceOf(UnauthorizedActionException.class);
    }

    @Test
    void submitApplicationTransitionsFromSubmittedToUnderReview() {
        LoanApplication application = buildApplication(1L, ApplicationStatus.SUBMITTED, "applicant@example.com");
        when(loanApplicationRepository.findById(1L)).thenReturn(Optional.of(application));

        LoanApplicationResponse response = loanApplicationService.submitApplication(1L, "applicant@example.com");

        assertThat(response.getStatus()).isEqualTo(ApplicationStatus.UNDER_REVIEW);
        verify(auditLogService).log(eq(1L), eq(AuditAction.SUBMITTED), eq(ApplicationStatus.SUBMITTED),
                eq(ApplicationStatus.UNDER_REVIEW), eq("applicant@example.com"), any());
    }

    @Test
    void getApplicationsScopesResultsToOwnerForApplicantRole() {
        when(loanApplicationRepository.findByEmailIgnoreCase("applicant@example.com"))
                .thenReturn(List.of(buildApplication(1L, ApplicationStatus.SUBMITTED, "applicant@example.com")));

        List<LoanApplicationResponse> result = loanApplicationService.getApplications("applicant@example.com", Role.APPLICANT);

        assertThat(result).hasSize(1);
        verify(loanApplicationRepository, never()).findAll();
    }
}
