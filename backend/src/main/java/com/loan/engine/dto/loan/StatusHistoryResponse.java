package com.loan.engine.dto.loan;

import com.loan.engine.entity.ApplicationStatus;
import com.loan.engine.entity.ApplicationStatusHistory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatusHistoryResponse {

    private Long id;
    private ApplicationStatus previousStatus;
    private ApplicationStatus currentStatus;
    private String changedBy;
    private String changeReason;
    private LocalDateTime changedAt;

    public static StatusHistoryResponse fromEntity(ApplicationStatusHistory history) {
        return StatusHistoryResponse.builder()
                .id(history.getId())
                .previousStatus(history.getPreviousStatus())
                .currentStatus(history.getCurrentStatus())
                .changedBy(history.getChangedBy())
                .changeReason(history.getChangeReason())
                .changedAt(history.getChangedAt())
                .build();
    }
}
