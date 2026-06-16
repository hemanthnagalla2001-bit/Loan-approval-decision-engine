package com.loan.engine.rules;

import com.loan.engine.entity.ApplicationStatus;
import com.loan.engine.entity.BusinessRule;
import com.loan.engine.entity.LoanApplication;
import com.loan.engine.repository.BusinessRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

@Component
@RequiredArgsConstructor
public class DecisionEngine {

    private final BusinessRuleRepository businessRuleRepository;

    public DecisionResult decide(LoanApplication application) {
        BigDecimal creditScore = BigDecimal.valueOf(application.getCreditScore());
        BigDecimal annualIncome = application.getAnnualIncome();
        BigDecimal debtToIncome = calculateDebtToIncomeRatio(application);
        BigDecimal loanToIncome = calculateLoanToIncomeRatio(application);

        BigDecimal minCreditScore = threshold(RuleCodes.MIN_CREDIT_SCORE, RuleCodes.DEFAULT_MIN_CREDIT_SCORE, true);
        if (creditScore.compareTo(minCreditScore) < 0) {
            return new DecisionResult(ApplicationStatus.REJECTED,
                    "Credit score " + application.getCreditScore() + " is below the minimum required score of " + minCreditScore);
        }

        BigDecimal minIncome = threshold(RuleCodes.MIN_ANNUAL_INCOME, RuleCodes.DEFAULT_MIN_ANNUAL_INCOME, true);
        if (annualIncome.compareTo(minIncome) < 0) {
            return new DecisionResult(ApplicationStatus.MANUAL_REVIEW,
                    "Annual income " + annualIncome + " is below the minimum threshold of " + minIncome + " and requires manual review");
        }

        BigDecimal maxDti = threshold(RuleCodes.MAX_DEBT_TO_INCOME, RuleCodes.DEFAULT_MAX_DEBT_TO_INCOME, false);
        if (debtToIncome.compareTo(maxDti) > 0) {
            return new DecisionResult(ApplicationStatus.REJECTED,
                    "Debt-to-income ratio " + debtToIncome + " exceeds the maximum allowed ratio of " + maxDti);
        }

        BigDecimal maxLoanToIncome = threshold(RuleCodes.MAX_LOAN_TO_INCOME_MULTIPLE, RuleCodes.DEFAULT_MAX_LOAN_TO_INCOME_MULTIPLE, false);
        if (loanToIncome.compareTo(maxLoanToIncome) > 0) {
            return new DecisionResult(ApplicationStatus.MANUAL_REVIEW,
                    "Requested loan amount is " + loanToIncome + " times the annual income, exceeding the threshold of "
                            + maxLoanToIncome + " and requires manual review");
        }

        BigDecimal autoApproveCreditScore = threshold(RuleCodes.AUTO_APPROVE_MIN_CREDIT_SCORE, RuleCodes.DEFAULT_AUTO_APPROVE_MIN_CREDIT_SCORE, true);
        BigDecimal autoApproveIncome = threshold(RuleCodes.AUTO_APPROVE_MIN_INCOME, RuleCodes.DEFAULT_AUTO_APPROVE_MIN_INCOME, true);
        BigDecimal autoApproveDti = threshold(RuleCodes.AUTO_APPROVE_MAX_DTI, RuleCodes.DEFAULT_AUTO_APPROVE_MAX_DTI, false);
        BigDecimal autoApproveLoanToIncome = threshold(RuleCodes.AUTO_APPROVE_MAX_LOAN_TO_INCOME_MULTIPLE,
                RuleCodes.DEFAULT_AUTO_APPROVE_MAX_LOAN_TO_INCOME_MULTIPLE, false);

        boolean qualifiesForAutoApproval = creditScore.compareTo(autoApproveCreditScore) >= 0
                && annualIncome.compareTo(autoApproveIncome) >= 0
                && debtToIncome.compareTo(autoApproveDti) <= 0
                && loanToIncome.compareTo(autoApproveLoanToIncome) <= 0;

        if (qualifiesForAutoApproval) {
            return new DecisionResult(ApplicationStatus.APPROVED,
                    "Application meets all automatic approval criteria: credit score, income, debt-to-income ratio and loan-to-income ratio are within approved limits");
        }

        return new DecisionResult(ApplicationStatus.MANUAL_REVIEW,
                "Application does not meet automatic approval or rejection criteria and requires manual review");
    }

    public BigDecimal calculateDebtToIncomeRatio(LoanApplication application) {
        if (application.getAnnualIncome().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ONE;
        }
        return application.getExistingDebt().divide(application.getAnnualIncome(), MathContext.DECIMAL64)
                .setScale(4, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateLoanToIncomeRatio(LoanApplication application) {
        if (application.getAnnualIncome().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.valueOf(Integer.MAX_VALUE);
        }
        return application.getLoanAmount().divide(application.getAnnualIncome(), MathContext.DECIMAL64)
                .setScale(4, RoundingMode.HALF_UP);
    }

    private BigDecimal threshold(String ruleCode, BigDecimal defaultValue, boolean useMin) {
        return businessRuleRepository.findByRuleCodeAndActiveTrue(ruleCode)
                .map(rule -> useMin ? rule.getMinValue() : rule.getMaxValue())
                .filter(value -> value != null)
                .orElse(defaultValue);
    }
}
