package com.loan.engine.dto.loan;

import com.loan.engine.entity.ApplicationStatus;
import com.loan.engine.entity.RiskGrade;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationStatusResponse {

    private Long applicationId;
    private String applicationNumber;
    private ApplicationStatus status;
    private RiskGrade riskGrade;
    private String decisionReason;
}
