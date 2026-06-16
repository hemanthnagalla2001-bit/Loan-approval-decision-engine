package com.loan.engine.controller;

import com.loan.engine.dto.loan.ApplicationStatusResponse;
import com.loan.engine.dto.loan.LoanApplicationRequest;
import com.loan.engine.dto.loan.LoanApplicationResponse;
import com.loan.engine.dto.loan.StatusHistoryResponse;
import com.loan.engine.security.SecurityUser;
import com.loan.engine.service.LoanApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loan-applications")
@RequiredArgsConstructor
public class LoanApplicationController {

    private final LoanApplicationService loanApplicationService;

    @PostMapping
    @PreAuthorize("hasAnyRole('APPLICANT','ADMIN')")
    public ResponseEntity<LoanApplicationResponse> createApplication(@Valid @RequestBody LoanApplicationRequest request,
                                                                       @AuthenticationPrincipal SecurityUser principal) {
        LoanApplicationResponse response = loanApplicationService.createApplication(request, principal.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<LoanApplicationResponse>> getApplications(@AuthenticationPrincipal SecurityUser principal) {
        return ResponseEntity.ok(loanApplicationService.getApplications(principal.getUsername(), principal.getUser().getRole()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoanApplicationResponse> getApplicationById(@PathVariable Long id,
                                                                        @AuthenticationPrincipal SecurityUser principal) {
        return ResponseEntity.ok(
                loanApplicationService.getApplicationById(id, principal.getUsername(), principal.getUser().getRole()));
    }

    @GetMapping("/application-number/{applicationNumber}")
    public ResponseEntity<LoanApplicationResponse> getApplicationByNumber(@PathVariable String applicationNumber,
                                                                            @AuthenticationPrincipal SecurityUser principal) {
        return ResponseEntity.ok(loanApplicationService.getApplicationByNumber(
                applicationNumber, principal.getUsername(), principal.getUser().getRole()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LoanApplicationResponse> updateApplication(@PathVariable Long id,
                                                                       @Valid @RequestBody LoanApplicationRequest request,
                                                                       @AuthenticationPrincipal SecurityUser principal) {
        return ResponseEntity.ok(loanApplicationService.updateApplication(
                id, request, principal.getUsername(), principal.getUser().getRole()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteApplication(@PathVariable Long id, @AuthenticationPrincipal SecurityUser principal) {
        loanApplicationService.deleteApplication(id, principal.getUsername(), principal.getUser().getRole());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<LoanApplicationResponse> submitApplication(@PathVariable Long id,
                                                                       @AuthenticationPrincipal SecurityUser principal) {
        return ResponseEntity.ok(loanApplicationService.submitApplication(id, principal.getUsername()));
    }

    @PostMapping("/{id}/evaluate")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER','ADMIN')")
    public ResponseEntity<LoanApplicationResponse> evaluateApplication(@PathVariable Long id,
                                                                         @AuthenticationPrincipal SecurityUser principal) {
        return ResponseEntity.ok(loanApplicationService.evaluateApplication(id, principal.getUsername()));
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<ApplicationStatusResponse> getApplicationStatus(@PathVariable Long id) {
        return ResponseEntity.ok(loanApplicationService.getApplicationStatus(id));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<StatusHistoryResponse>> getApplicationHistory(@PathVariable Long id) {
        return ResponseEntity.ok(loanApplicationService.getApplicationHistory(id));
    }
}
