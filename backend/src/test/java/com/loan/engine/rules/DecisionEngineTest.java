package com.loan.engine.rules;

import com.loan.engine.entity.ApplicationStatus;
import com.loan.engine.entity.EmploymentStatus;
import com.loan.engine.entity.LoanApplication;
import com.loan.engine.entity.LoanPurpose;
import com.loan.engine.repository.BusinessRuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class DecisionEngineTest {

    @Mock
    private BusinessRuleRepository businessRuleRepository;

    private DecisionEngine decisionEngine;

    @BeforeEach
    void setUp() {
        lenient().when(businessRuleRepository.findByRuleCodeAndActiveTrue(any())).thenReturn(java.util.Optional.empty());
        decisionEngine = new DecisionEngine(businessRuleRepository);
    }

    private LoanApplication.LoanApplicationBuilder baseApplication() {
        return LoanApplication.builder()
                .applicationNumber("LN-TEST-0001")
                .applicantName("Test Applicant")
                .email("applicant@example.com")
                .phone("555-000-0000")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .loanPurpose(LoanPurpose.PERSONAL)
                .loanTermMonths(36)
                .status(ApplicationStatus.SUBMITTED);
    }

    @Test
    void approvesAutomaticallyWhenAllCriteriaAreMet() {
        LoanApplication application = baseApplication()
                .employmentStatus(EmploymentStatus.EMPLOYED)
                .creditScore(740)
                .annualIncome(new BigDecimal("70000"))
                .loanAmount(new BigDecimal("100000"))
                .existingDebt(new BigDecimal("10000"))
                .build();

        DecisionResult result = decisionEngine.decide(application);

        assertThat(result.status()).isEqualTo(ApplicationStatus.APPROVED);
    }

    @Test
    void rejectsWhenCreditScoreIsBelowMinimum() {
        LoanApplication application = baseApplication()
                .employmentStatus(EmploymentStatus.EMPLOYED)
                .creditScore(580)
                .annualIncome(new BigDecimal("70000"))
                .loanAmount(new BigDecimal("20000"))
                .existingDebt(new BigDecimal("5000"))
                .build();

        DecisionResult result = decisionEngine.decide(application);

        assertThat(result.status()).isEqualTo(ApplicationStatus.REJECTED);
        assertThat(result.reason()).contains("Credit score");
    }

    @Test
    void rejectsWhenDebtToIncomeRatioExceedsMaximum() {
        LoanApplication application = baseApplication()
                .employmentStatus(EmploymentStatus.EMPLOYED)
                .creditScore(650)
                .annualIncome(new BigDecimal("50000"))
                .loanAmount(new BigDecimal("20000"))
                .existingDebt(new BigDecimal("30000"))
                .build();

        DecisionResult result = decisionEngine.decide(application);

        assertThat(result.status()).isEqualTo(ApplicationStatus.REJECTED);
        assertThat(result.reason()).contains("Debt-to-income");
    }

    @Test
    void sendsToManualReviewWhenIncomeIsBelowMinimum() {
        LoanApplication application = baseApplication()
                .employmentStatus(EmploymentStatus.EMPLOYED)
                .creditScore(650)
                .annualIncome(new BigDecimal("20000"))
                .loanAmount(new BigDecimal("10000"))
                .existingDebt(new BigDecimal("2000"))
                .build();

        DecisionResult result = decisionEngine.decide(application);

        assertThat(result.status()).isEqualTo(ApplicationStatus.MANUAL_REVIEW);
        assertThat(result.reason()).contains("income");
    }

    @Test
    void sendsToManualReviewWhenLoanAmountExceedsIncomeMultiple() {
        LoanApplication application = baseApplication()
                .employmentStatus(EmploymentStatus.EMPLOYED)
                .creditScore(650)
                .annualIncome(new BigDecimal("50000"))
                .loanAmount(new BigDecimal("300000"))
                .existingDebt(new BigDecimal("5000"))
                .build();

        DecisionResult result = decisionEngine.decide(application);

        assertThat(result.status()).isEqualTo(ApplicationStatus.MANUAL_REVIEW);
    }

    @Test
    void sendsToManualReviewWhenNoRuleConditionIsFullyMet() {
        LoanApplication application = baseApplication()
                .employmentStatus(EmploymentStatus.EMPLOYED)
                .creditScore(650)
                .annualIncome(new BigDecimal("50000"))
                .loanAmount(new BigDecimal("100000"))
                .existingDebt(new BigDecimal("5000"))
                .build();

        DecisionResult result = decisionEngine.decide(application);

        assertThat(result.status()).isEqualTo(ApplicationStatus.MANUAL_REVIEW);
    }
}
