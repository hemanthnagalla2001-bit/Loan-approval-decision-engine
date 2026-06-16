package com.loan.engine.controller;

import com.loan.engine.dto.rule.BusinessRuleRequest;
import com.loan.engine.dto.rule.BusinessRuleResponse;
import com.loan.engine.service.BusinessRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/business-rules")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class BusinessRuleController {

    private final BusinessRuleService businessRuleService;

    @PostMapping
    public ResponseEntity<BusinessRuleResponse> createRule(@Valid @RequestBody BusinessRuleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(businessRuleService.createRule(request));
    }

    @GetMapping
    public ResponseEntity<List<BusinessRuleResponse>> getAllRules() {
        return ResponseEntity.ok(businessRuleService.getAllRules());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BusinessRuleResponse> getRuleById(@PathVariable Long id) {
        return ResponseEntity.ok(businessRuleService.getRuleById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BusinessRuleResponse> updateRule(@PathVariable Long id, @Valid @RequestBody BusinessRuleRequest request) {
        return ResponseEntity.ok(businessRuleService.updateRule(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable Long id) {
        businessRuleService.deleteRule(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<BusinessRuleResponse> activateRule(@PathVariable Long id) {
        return ResponseEntity.ok(businessRuleService.activateRule(id));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<BusinessRuleResponse> deactivateRule(@PathVariable Long id) {
        return ResponseEntity.ok(businessRuleService.deactivateRule(id));
    }
}
