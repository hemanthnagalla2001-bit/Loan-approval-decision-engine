package com.loan.engine.dto.rule;

import com.loan.engine.entity.RuleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BusinessRuleRequest {

    @NotBlank(message = "Rule name is required")
    private String ruleName;

    @NotBlank(message = "Rule code is required")
    private String ruleCode;

    private String ruleDescription;

    @NotNull(message = "Rule type is required")
    private RuleType ruleType;

    private BigDecimal minValue;

    private BigDecimal maxValue;

    private Boolean active;
}
