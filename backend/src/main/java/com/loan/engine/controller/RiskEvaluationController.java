package com.loan.engine.controller;

import com.loan.engine.dto.risk.RiskEvaluationResponse;
import com.loan.engine.service.RiskEvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/risk-evaluations")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('LOAN_OFFICER','ADMIN')")
public class RiskEvaluationController {

    private final RiskEvaluationService riskEvaluationService;

    @PostMapping("/{applicationId}")
    public ResponseEntity<RiskEvaluationResponse> evaluate(@PathVariable Long applicationId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(riskEvaluationService.evaluateApplication(applicationId));
    }

    @GetMapping("/{applicationId}")
    public ResponseEntity<RiskEvaluationResponse> getLatestEvaluation(@PathVariable Long applicationId) {
        return ResponseEntity.ok(riskEvaluationService.getLatestEvaluation(applicationId));
    }
}
