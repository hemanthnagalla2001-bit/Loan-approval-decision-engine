package com.loan.engine.dto.rule;

import com.loan.engine.entity.BusinessRule;
import com.loan.engine.entity.RuleType;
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
public class BusinessRuleResponse {

    private Long id;
    private String ruleName;
    private String ruleCode;
    private String ruleDescription;
    private RuleType ruleType;
    private BigDecimal minValue;
    private BigDecimal maxValue;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static BusinessRuleResponse fromEntity(BusinessRule rule) {
        return BusinessRuleResponse.builder()
                .id(rule.getId())
                .ruleName(rule.getRuleName())
                .ruleCode(rule.getRuleCode())
                .ruleDescription(rule.getRuleDescription())
                .ruleType(rule.getRuleType())
                .minValue(rule.getMinValue())
                .maxValue(rule.getMaxValue())
                .active(rule.isActive())
                .createdAt(rule.getCreatedAt())
                .updatedAt(rule.getUpdatedAt())
                .build();
    }
}
