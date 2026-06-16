package com.loan.engine.dto.risk;

import com.loan.engine.entity.RiskEvaluation;
import com.loan.engine.entity.RiskGrade;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskEvaluationResponse {

    private Long id;
    private Long loanApplicationId;
    private BigDecimal incomeScore;
    private BigDecimal creditScoreScore;
    private BigDecimal debtToIncomeScore;
    private BigDecimal employmentScore;
    private BigDecimal totalRiskScore;
    private RiskGrade riskGrade;
    private String recommendation;
    private LocalDateTime evaluatedAt;

    public static RiskEvaluationResponse fromEntity(RiskEvaluation evaluation) {
        return RiskEvaluationResponse.builder()
                .id(evaluation.getId())
                .loanApplicationId(evaluation.getLoanApplication().getId())
                .incomeScore(evaluation.getIncomeScore())
                .creditScoreScore(evaluation.getCreditScoreScore())
                .debtToIncomeScore(evaluation.getDebtToIncomeScore())
                .employmentScore(evaluation.getEmploymentScore())
                .totalRiskScore(evaluation.getTotalRiskScore())
                .riskGrade(evaluation.getRiskGrade())
                .recommendation(evaluation.getRecommendation())
                .evaluatedAt(evaluation.getEvaluatedAt())
                .build();
    }
}
