package com.loan.engine.rules;

import com.loan.engine.entity.ApplicationStatus;

public record DecisionResult(ApplicationStatus status, String reason) {
}
