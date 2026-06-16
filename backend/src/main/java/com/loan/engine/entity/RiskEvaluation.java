package com.loan.engine.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "risk_evaluations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_application_id", nullable = false)
    private LoanApplication loanApplication;

    @Column(name = "income_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal incomeScore;

    @Column(name = "credit_score_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal creditScoreScore;

    @Column(name = "debt_to_income_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal debtToIncomeScore;

    @Column(name = "employment_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal employmentScore;

    @Column(name = "total_risk_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal totalRiskScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_grade", nullable = false)
    private RiskGrade riskGrade;

    @Column(length = 500)
    private String recommendation;

    @Column(name = "evaluated_at", nullable = false)
    private LocalDateTime evaluatedAt;

    @PrePersist
    protected void onCreate() {
        this.evaluatedAt = LocalDateTime.now();
    }
}
