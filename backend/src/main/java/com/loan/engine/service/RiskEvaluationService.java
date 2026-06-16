package com.loan.engine.service;

import com.loan.engine.dto.risk.RiskEvaluationResponse;
import com.loan.engine.entity.EmploymentStatus;
import com.loan.engine.entity.LoanApplication;
import com.loan.engine.entity.RiskEvaluation;
import com.loan.engine.entity.RiskGrade;
import com.loan.engine.exception.ResourceNotFoundException;
import com.loan.engine.repository.LoanApplicationRepository;
import com.loan.engine.repository.RiskEvaluationRepository;
import com.loan.engine.rules.DecisionEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class RiskEvaluationService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal CREDIT_SCORE_FLOOR = BigDecimal.valueOf(300);
    private static final BigDecimal CREDIT_SCORE_RANGE = BigDecimal.valueOf(550);
    private static final BigDecimal INCOME_BENCHMARK = BigDecimal.valueOf(100000);

    private static final BigDecimal WEIGHT_CREDIT_SCORE = new BigDecimal("0.35");
    private static final BigDecimal WEIGHT_INCOME = new BigDecimal("0.25");
    private static final BigDecimal WEIGHT_DEBT_TO_INCOME = new BigDecimal("0.25");
    private static final BigDecimal WEIGHT_EMPLOYMENT = new BigDecimal("0.15");

    private static final BigDecimal LOW_RISK_THRESHOLD = BigDecimal.valueOf(75);
    private static final BigDecimal MEDIUM_RISK_THRESHOLD = BigDecimal.valueOf(50);

    private final RiskEvaluationRepository riskEvaluationRepository;
    private final LoanApplicationRepository loanApplicationRepository;
    private final DecisionEngine decisionEngine;

    @Transactional
    public RiskEvaluationResponse evaluateApplication(Long applicationId) {
        LoanApplication application = loanApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found with id: " + applicationId));

        RiskEvaluation evaluation = evaluate(application);
        return RiskEvaluationResponse.fromEntity(evaluation);
    }

    @Transactional
    public RiskEvaluation evaluate(LoanApplication application) {
        BigDecimal creditScoreScore = calculateCreditScoreScore(application.getCreditScore());
        BigDecimal incomeScore = calculateIncomeScore(application.getAnnualIncome());
        BigDecimal debtToIncomeScore = calculateDebtToIncomeScore(decisionEngine.calculateDebtToIncomeRatio(application));
        BigDecimal employmentScore = calculateEmploymentScore(application.getEmploymentStatus());

        BigDecimal totalRiskScore = creditScoreScore.multiply(WEIGHT_CREDIT_SCORE)
                .add(incomeScore.multiply(WEIGHT_INCOME))
                .add(debtToIncomeScore.multiply(WEIGHT_DEBT_TO_INCOME))
                .add(employmentScore.multiply(WEIGHT_EMPLOYMENT))
                .setScale(2, RoundingMode.HALF_UP);

        RiskGrade riskGrade = determineRiskGrade(totalRiskScore);

        RiskEvaluation evaluation = RiskEvaluation.builder()
                .loanApplication(application)
                .incomeScore(incomeScore)
                .creditScoreScore(creditScoreScore)
                .debtToIncomeScore(debtToIncomeScore)
                .employmentScore(employmentScore)
                .totalRiskScore(totalRiskScore)
                .riskGrade(riskGrade)
                .recommendation(buildRecommendation(riskGrade))
                .build();

        RiskEvaluation saved = riskEvaluationRepository.save(evaluation);

        application.setRiskGrade(riskGrade);
        loanApplicationRepository.save(application);

        return saved;
    }

    public RiskEvaluationResponse getLatestEvaluation(Long applicationId) {
        RiskEvaluation evaluation = riskEvaluationRepository.findFirstByLoanApplicationIdOrderByEvaluatedAtDesc(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("No risk evaluation found for application id: " + applicationId));
        return RiskEvaluationResponse.fromEntity(evaluation);
    }

    private BigDecimal calculateCreditScoreScore(Integer creditScore) {
        BigDecimal score = BigDecimal.valueOf(creditScore).subtract(CREDIT_SCORE_FLOOR)
                .divide(CREDIT_SCORE_RANGE, 6, RoundingMode.HALF_UP)
                .multiply(HUNDRED);
        return clamp(score);
    }

    private BigDecimal calculateIncomeScore(BigDecimal annualIncome) {
        BigDecimal score = annualIncome.divide(INCOME_BENCHMARK, 6, RoundingMode.HALF_UP).multiply(HUNDRED);
        return clamp(score);
    }

    private BigDecimal calculateDebtToIncomeScore(BigDecimal debtToIncomeRatio) {
        BigDecimal score = HUNDRED.subtract(debtToIncomeRatio.multiply(HUNDRED));
        return clamp(score);
    }

    private BigDecimal calculateEmploymentScore(EmploymentStatus employmentStatus) {
        return switch (employmentStatus) {
            case EMPLOYED -> BigDecimal.valueOf(100);
            case SELF_EMPLOYED -> BigDecimal.valueOf(80);
            case RETIRED -> BigDecimal.valueOf(70);
            case STUDENT -> BigDecimal.valueOf(50);
            case UNEMPLOYED -> BigDecimal.valueOf(20);
        };
    }

    private RiskGrade determineRiskGrade(BigDecimal totalRiskScore) {
        if (totalRiskScore.compareTo(LOW_RISK_THRESHOLD) >= 0) {
            return RiskGrade.LOW;
        } else if (totalRiskScore.compareTo(MEDIUM_RISK_THRESHOLD) >= 0) {
            return RiskGrade.MEDIUM;
        }
        return RiskGrade.HIGH;
    }

    private String buildRecommendation(RiskGrade riskGrade) {
        return switch (riskGrade) {
            case LOW -> "Low risk profile - recommended for approval";
            case MEDIUM -> "Medium risk profile - recommend manual review";
            case HIGH -> "High risk profile - recommend rejection or additional verification";
        };
    }

    private BigDecimal clamp(BigDecimal value) {
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (value.compareTo(HUNDRED) > 0) {
            return HUNDRED.setScale(2, RoundingMode.HALF_UP);
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
