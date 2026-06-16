package com.loan.engine.dto.loan;

import com.loan.engine.entity.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanApplicationResponse {

    private Long id;
    private String applicationNumber;
    private String applicantName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private EmploymentStatus employmentStatus;
    private BigDecimal annualIncome;
    private Integer creditScore;
    private BigDecimal loanAmount;
    private LoanPurpose loanPurpose;
    private Integer loanTermMonths;
    private BigDecimal existingDebt;
    private ApplicationStatus status;
    private RiskGrade riskGrade;
    private String decisionReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static LoanApplicationResponse fromEntity(LoanApplication application) {
        return LoanApplicationResponse.builder()
                .id(application.getId())
                .applicationNumber(application.getApplicationNumber())
                .applicantName(application.getApplicantName())
                .email(application.getEmail())
                .phone(application.getPhone())
                .dateOfBirth(application.getDateOfBirth())
                .employmentStatus(application.getEmploymentStatus())
                .annualIncome(application.getAnnualIncome())
                .creditScore(application.getCreditScore())
                .loanAmount(application.getLoanAmount())
                .loanPurpose(application.getLoanPurpose())
                .loanTermMonths(application.getLoanTermMonths())
                .existingDebt(application.getExistingDebt())
                .status(application.getStatus())
                .riskGrade(application.getRiskGrade())
                .decisionReason(application.getDecisionReason())
                .createdAt(application.getCreatedAt())
                .updatedAt(application.getUpdatedAt())
                .build();
    }
}
