package com.loan.engine.dto.dashboard;

import com.loan.engine.dto.loan.LoanApplicationResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryResponse {

    private long totalApplications;
    private long approvedApplications;
    private long rejectedApplications;
    private long manualReviewApplications;
    private BigDecimal averageLoanAmount;
    private BigDecimal approvalRate;
    private BigDecimal rejectionRate;
    private Map<String, Long> applicationsByStatus;
    private Map<String, Long> applicationsByRiskGrade;
    private List<LoanApplicationResponse> recentApplications;
}
