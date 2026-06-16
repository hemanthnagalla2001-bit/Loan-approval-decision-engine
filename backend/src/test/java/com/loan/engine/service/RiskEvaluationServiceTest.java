package com.loan.engine.service;

import com.loan.engine.entity.*;
import com.loan.engine.repository.LoanApplicationRepository;
import com.loan.engine.repository.RiskEvaluationRepository;
import com.loan.engine.rules.DecisionEngine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RiskEvaluationServiceTest {

    @Mock
    private RiskEvaluationRepository riskEvaluationRepository;

    @Mock
    private LoanApplicationRepository loanApplicationRepository;

    @Mock
    private DecisionEngine decisionEngine;

    @InjectMocks
    private RiskEvaluationService riskEvaluationService;

    private LoanApplication buildApplication(int creditScore, String income, String debt, EmploymentStatus status) {
        return LoanApplication.builder()
                .id(1L)
                .applicationNumber("LN-TEST-0001")
                .applicantName("Test Applicant")
                .email("applicant@example.com")
                .phone("555-000-0000")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .employmentStatus(status)
                .annualIncome(new BigDecimal(income))
                .creditScore(creditScore)
                .loanAmount(new BigDecimal("20000"))
                .loanPurpose(LoanPurpose.PERSONAL)
                .loanTermMonths(36)
                .existingDebt(new BigDecimal(debt))
                .status(ApplicationStatus.SUBMITTED)
                .build();
    }

    @Test
    void assignsLowRiskGradeForStrongApplicant() {
        LoanApplication application = buildApplication(800, "120000", "5000", EmploymentStatus.EMPLOYED);
        when(decisionEngine.calculateDebtToIncomeRatio(application)).thenReturn(new BigDecimal("0.05"));
        when(riskEvaluationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        RiskEvaluation evaluation = riskEvaluationService.evaluate(application);

        assertThat(evaluation.getRiskGrade()).isEqualTo(RiskGrade.LOW);
        assertThat(application.getRiskGrade()).isEqualTo(RiskGrade.LOW);
        verify(loanApplicationRepository).save(application);
    }

    @Test
    void assignsHighRiskGradeForWeakApplicant() {
        LoanApplication application = buildApplication(310, "10000", "9000", EmploymentStatus.UNEMPLOYED);
        when(decisionEngine.calculateDebtToIncomeRatio(application)).thenReturn(new BigDecimal("0.9"));
        when(riskEvaluationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        RiskEvaluation evaluation = riskEvaluationService.evaluate(application);

        assertThat(evaluation.getRiskGrade()).isEqualTo(RiskGrade.HIGH);
    }

    @Test
    void totalRiskScoreIsWeightedAverageOfComponentScores() {
        LoanApplication application = buildApplication(575, "100000", "0", EmploymentStatus.EMPLOYED);
        when(decisionEngine.calculateDebtToIncomeRatio(application)).thenReturn(BigDecimal.ZERO);
        when(riskEvaluationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        RiskEvaluation evaluation = riskEvaluationService.evaluate(application);

        BigDecimal expected = evaluation.getCreditScoreScore().multiply(new BigDecimal("0.35"))
                .add(evaluation.getIncomeScore().multiply(new BigDecimal("0.25")))
                .add(evaluation.getDebtToIncomeScore().multiply(new BigDecimal("0.25")))
                .add(evaluation.getEmploymentScore().multiply(new BigDecimal("0.15")))
                .setScale(2, java.math.RoundingMode.HALF_UP);

        assertThat(evaluation.getTotalRiskScore()).isEqualTo(expected);
    }
}
