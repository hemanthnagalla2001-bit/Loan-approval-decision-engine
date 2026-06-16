package com.loan.engine.service;

import com.loan.engine.audit.AuditAction;
import com.loan.engine.audit.AuditLogService;
import com.loan.engine.dto.loan.ApplicationStatusResponse;
import com.loan.engine.dto.loan.LoanApplicationRequest;
import com.loan.engine.dto.loan.LoanApplicationResponse;
import com.loan.engine.dto.loan.StatusHistoryResponse;
import com.loan.engine.entity.*;
import com.loan.engine.exception.InvalidApplicationStateException;
import com.loan.engine.exception.ResourceNotFoundException;
import com.loan.engine.exception.UnauthorizedActionException;
import com.loan.engine.repository.ApplicationStatusHistoryRepository;
import com.loan.engine.repository.LoanApplicationRepository;
import com.loan.engine.repository.RiskEvaluationRepository;
import com.loan.engine.rules.DecisionEngine;
import com.loan.engine.rules.DecisionResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoanApplicationService {

    private static final Set<ApplicationStatus> EVALUABLE_STATUSES = Set.of(
            ApplicationStatus.SUBMITTED, ApplicationStatus.UNDER_REVIEW);

    private final LoanApplicationRepository loanApplicationRepository;
    private final ApplicationStatusHistoryRepository statusHistoryRepository;
    private final RiskEvaluationRepository riskEvaluationRepository;
    private final AuditLogService auditLogService;
    private final RiskEvaluationService riskEvaluationService;
    private final DecisionEngine decisionEngine;

    @Transactional
    public LoanApplicationResponse createApplication(LoanApplicationRequest request, String performedBy) {
        LoanApplication application = LoanApplication.builder()
                .applicationNumber(generateApplicationNumber())
                .applicantName(request.getApplicantName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .dateOfBirth(request.getDateOfBirth())
                .employmentStatus(request.getEmploymentStatus())
                .annualIncome(request.getAnnualIncome())
                .creditScore(request.getCreditScore())
                .loanAmount(request.getLoanAmount())
                .loanPurpose(request.getLoanPurpose())
                .loanTermMonths(request.getLoanTermMonths())
                .existingDebt(request.getExistingDebt())
                .status(ApplicationStatus.SUBMITTED)
                .build();

        LoanApplication saved = loanApplicationRepository.save(application);

        recordStatusHistory(saved, null, ApplicationStatus.SUBMITTED, performedBy, "Application created");
        auditLogService.log(saved.getId(), AuditAction.CREATED, null, ApplicationStatus.SUBMITTED,
                performedBy, "Loan application " + saved.getApplicationNumber() + " created");

        return LoanApplicationResponse.fromEntity(saved);
    }

    public List<LoanApplicationResponse> getApplications(String currentUserEmail, Role role) {
        List<LoanApplication> applications = role == Role.APPLICANT
                ? loanApplicationRepository.findByEmailIgnoreCase(currentUserEmail)
                : loanApplicationRepository.findAll();

        return applications.stream().map(LoanApplicationResponse::fromEntity).toList();
    }

    public LoanApplicationResponse getApplicationById(Long id, String currentUserEmail, Role role) {
        LoanApplication application = findApplicationOrThrow(id);
        verifyOwnership(application, currentUserEmail, role);
        return LoanApplicationResponse.fromEntity(application);
    }

    public LoanApplicationResponse getApplicationByNumber(String applicationNumber, String currentUserEmail, Role role) {
        LoanApplication application = loanApplicationRepository.findByApplicationNumber(applicationNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found with number: " + applicationNumber));
        verifyOwnership(application, currentUserEmail, role);
        return LoanApplicationResponse.fromEntity(application);
    }

    @Transactional
    public LoanApplicationResponse updateApplication(Long id, LoanApplicationRequest request, String currentUserEmail, Role role) {
        LoanApplication application = findApplicationOrThrow(id);
        verifyOwnership(application, currentUserEmail, role);

        if (application.getStatus() != ApplicationStatus.SUBMITTED) {
            throw new InvalidApplicationStateException(
                    "Application can only be updated while in SUBMITTED status, current status is " + application.getStatus());
        }

        application.setApplicantName(request.getApplicantName());
        application.setEmail(request.getEmail());
        application.setPhone(request.getPhone());
        application.setDateOfBirth(request.getDateOfBirth());
        application.setEmploymentStatus(request.getEmploymentStatus());
        application.setAnnualIncome(request.getAnnualIncome());
        application.setCreditScore(request.getCreditScore());
        application.setLoanAmount(request.getLoanAmount());
        application.setLoanPurpose(request.getLoanPurpose());
        application.setLoanTermMonths(request.getLoanTermMonths());
        application.setExistingDebt(request.getExistingDebt());

        LoanApplication saved = loanApplicationRepository.save(application);

        auditLogService.log(saved.getId(), AuditAction.UPDATED, saved.getStatus(), saved.getStatus(),
                currentUserEmail, "Loan application " + saved.getApplicationNumber() + " updated");

        return LoanApplicationResponse.fromEntity(saved);
    }

    @Transactional
    public void deleteApplication(Long id, String currentUserEmail, Role role) {
        LoanApplication application = findApplicationOrThrow(id);
        verifyOwnership(application, currentUserEmail, role);

        if (application.getStatus() != ApplicationStatus.SUBMITTED) {
            throw new InvalidApplicationStateException(
                    "Only applications in SUBMITTED status can be deleted, current status is " + application.getStatus());
        }

        auditLogService.log(application.getId(), AuditAction.DELETED, application.getStatus(), null,
                currentUserEmail, "Loan application " + application.getApplicationNumber() + " deleted");

        riskEvaluationRepository.deleteAll(
                riskEvaluationRepository.findByLoanApplicationIdOrderByEvaluatedAtDesc(application.getId()));
        statusHistoryRepository.deleteAll(
                statusHistoryRepository.findByLoanApplicationIdOrderByChangedAtAsc(application.getId()));
        loanApplicationRepository.delete(application);
    }

    @Transactional
    public LoanApplicationResponse submitApplication(Long id, String performedBy) {
        LoanApplication application = findApplicationOrThrow(id);

        if (application.getStatus() != ApplicationStatus.SUBMITTED) {
            throw new InvalidApplicationStateException(
                    "Only applications in SUBMITTED status can be submitted for review, current status is " + application.getStatus());
        }

        ApplicationStatus previousStatus = application.getStatus();
        application.setStatus(ApplicationStatus.UNDER_REVIEW);
        LoanApplication saved = loanApplicationRepository.save(application);

        recordStatusHistory(saved, previousStatus, ApplicationStatus.UNDER_REVIEW, performedBy, "Application submitted for review");
        auditLogService.log(saved.getId(), AuditAction.SUBMITTED, previousStatus, ApplicationStatus.UNDER_REVIEW,
                performedBy, "Application submitted for review");

        return LoanApplicationResponse.fromEntity(saved);
    }

    @Transactional
    public LoanApplicationResponse evaluateApplication(Long id, String performedBy) {
        LoanApplication application = findApplicationOrThrow(id);

        if (!EVALUABLE_STATUSES.contains(application.getStatus())) {
            throw new InvalidApplicationStateException(
                    "Only applications in SUBMITTED or UNDER_REVIEW status can be evaluated, current status is " + application.getStatus());
        }

        riskEvaluationService.evaluate(application);
        DecisionResult decision = decisionEngine.decide(application);

        ApplicationStatus previousStatus = application.getStatus();
        application.setStatus(decision.status());
        application.setDecisionReason(decision.reason());
        LoanApplication saved = loanApplicationRepository.save(application);

        auditLogService.log(saved.getId(), AuditAction.EVALUATED, previousStatus, decision.status(),
                performedBy, "Risk evaluation completed: " + decision.reason());

        recordStatusHistory(saved, previousStatus, decision.status(), performedBy, decision.reason());
        auditLogService.log(saved.getId(), mapDecisionToAction(decision.status()), previousStatus, decision.status(),
                performedBy, decision.reason());

        return LoanApplicationResponse.fromEntity(saved);
    }

    public ApplicationStatusResponse getApplicationStatus(Long id) {
        LoanApplication application = findApplicationOrThrow(id);
        return ApplicationStatusResponse.builder()
                .applicationId(application.getId())
                .applicationNumber(application.getApplicationNumber())
                .status(application.getStatus())
                .riskGrade(application.getRiskGrade())
                .decisionReason(application.getDecisionReason())
                .build();
    }

    public List<StatusHistoryResponse> getApplicationHistory(Long id) {
        findApplicationOrThrow(id);
        return statusHistoryRepository.findByLoanApplicationIdOrderByChangedAtAsc(id).stream()
                .map(StatusHistoryResponse::fromEntity)
                .toList();
    }

    private void recordStatusHistory(LoanApplication application, ApplicationStatus previousStatus,
                                      ApplicationStatus currentStatus, String changedBy, String changeReason) {
        ApplicationStatusHistory history = ApplicationStatusHistory.builder()
                .loanApplication(application)
                .previousStatus(previousStatus)
                .currentStatus(currentStatus)
                .changedBy(changedBy)
                .changeReason(changeReason)
                .build();
        statusHistoryRepository.save(history);
    }

    private AuditAction mapDecisionToAction(ApplicationStatus status) {
        return switch (status) {
            case APPROVED -> AuditAction.APPROVED;
            case REJECTED -> AuditAction.REJECTED;
            case MANUAL_REVIEW -> AuditAction.MANUAL_REVIEW;
            default -> AuditAction.EVALUATED;
        };
    }

    private void verifyOwnership(LoanApplication application, String currentUserEmail, Role role) {
        if (role == Role.APPLICANT && !application.getEmail().equalsIgnoreCase(currentUserEmail)) {
            throw new UnauthorizedActionException("You do not have access to this loan application");
        }
    }

    private LoanApplication findApplicationOrThrow(Long id) {
        return loanApplicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found with id: " + id));
    }

    private String generateApplicationNumber() {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String candidate;
        do {
            String randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
            candidate = "LN-" + datePart + "-" + randomPart;
        } while (loanApplicationRepository.existsByApplicationNumber(candidate));
        return candidate;
    }
}
