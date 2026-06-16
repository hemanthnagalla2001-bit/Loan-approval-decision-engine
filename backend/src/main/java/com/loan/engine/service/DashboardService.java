package com.loan.engine.service;

import com.loan.engine.dto.dashboard.DashboardSummaryResponse;
import com.loan.engine.dto.loan.LoanApplicationResponse;
import com.loan.engine.entity.ApplicationStatus;
import com.loan.engine.entity.RiskGrade;
import com.loan.engine.repository.LoanApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final LoanApplicationRepository loanApplicationRepository;

    public DashboardSummaryResponse getSummary() {
        long totalApplications = loanApplicationRepository.count();
        long approvedApplications = loanApplicationRepository.countByStatus(ApplicationStatus.APPROVED);
        long rejectedApplications = loanApplicationRepository.countByStatus(ApplicationStatus.REJECTED);
        long manualReviewApplications = loanApplicationRepository.countByStatus(ApplicationStatus.MANUAL_REVIEW);

        BigDecimal averageLoanAmount = loanApplicationRepository.findAverageLoanAmount();
        if (averageLoanAmount == null) {
            averageLoanAmount = BigDecimal.ZERO;
        }
        averageLoanAmount = averageLoanAmount.setScale(2, RoundingMode.HALF_UP);

        BigDecimal approvalRate = calculateRate(approvedApplications, totalApplications);
        BigDecimal rejectionRate = calculateRate(rejectedApplications, totalApplications);

        Map<String, Long> applicationsByStatus = new LinkedHashMap<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            applicationsByStatus.put(status.name(), loanApplicationRepository.countByStatus(status));
        }

        Map<String, Long> applicationsByRiskGrade = new LinkedHashMap<>();
        for (RiskGrade riskGrade : RiskGrade.values()) {
            applicationsByRiskGrade.put(riskGrade.name(), loanApplicationRepository.countByRiskGrade(riskGrade));
        }

        var recentApplications = loanApplicationRepository.findTop10ByOrderByCreatedAtDesc().stream()
                .map(LoanApplicationResponse::fromEntity)
                .toList();

        return DashboardSummaryResponse.builder()
                .totalApplications(totalApplications)
                .approvedApplications(approvedApplications)
                .rejectedApplications(rejectedApplications)
                .manualReviewApplications(manualReviewApplications)
                .averageLoanAmount(averageLoanAmount)
                .approvalRate(approvalRate)
                .rejectionRate(rejectionRate)
                .applicationsByStatus(applicationsByStatus)
                .applicationsByRiskGrade(applicationsByRiskGrade)
                .recentApplications(recentApplications)
                .build();
    }

    private BigDecimal calculateRate(long count, long total) {
        if (total == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(count)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }
}
