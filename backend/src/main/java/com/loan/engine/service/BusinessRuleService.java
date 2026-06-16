package com.loan.engine.service;

import com.loan.engine.dto.rule.BusinessRuleRequest;
import com.loan.engine.dto.rule.BusinessRuleResponse;
import com.loan.engine.entity.BusinessRule;
import com.loan.engine.exception.DuplicateResourceException;
import com.loan.engine.exception.ResourceNotFoundException;
import com.loan.engine.repository.BusinessRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BusinessRuleService {

    private final BusinessRuleRepository businessRuleRepository;

    @Transactional
    public BusinessRuleResponse createRule(BusinessRuleRequest request) {
        if (businessRuleRepository.existsByRuleCode(request.getRuleCode())) {
            throw new DuplicateResourceException("A business rule with code " + request.getRuleCode() + " already exists");
        }

        BusinessRule rule = BusinessRule.builder()
                .ruleName(request.getRuleName())
                .ruleCode(request.getRuleCode())
                .ruleDescription(request.getRuleDescription())
                .ruleType(request.getRuleType())
                .minValue(request.getMinValue())
                .maxValue(request.getMaxValue())
                .active(request.getActive() == null || request.getActive())
                .build();

        return BusinessRuleResponse.fromEntity(businessRuleRepository.save(rule));
    }

    public List<BusinessRuleResponse> getAllRules() {
        return businessRuleRepository.findAll().stream()
                .map(BusinessRuleResponse::fromEntity)
                .toList();
    }

    public BusinessRuleResponse getRuleById(Long id) {
        return BusinessRuleResponse.fromEntity(findRuleOrThrow(id));
    }

    @Transactional
    public BusinessRuleResponse updateRule(Long id, BusinessRuleRequest request) {
        BusinessRule rule = findRuleOrThrow(id);

        if (!rule.getRuleCode().equals(request.getRuleCode()) && businessRuleRepository.existsByRuleCode(request.getRuleCode())) {
            throw new DuplicateResourceException("A business rule with code " + request.getRuleCode() + " already exists");
        }

        rule.setRuleName(request.getRuleName());
        rule.setRuleCode(request.getRuleCode());
        rule.setRuleDescription(request.getRuleDescription());
        rule.setRuleType(request.getRuleType());
        rule.setMinValue(request.getMinValue());
        rule.setMaxValue(request.getMaxValue());
        if (request.getActive() != null) {
            rule.setActive(request.getActive());
        }

        return BusinessRuleResponse.fromEntity(businessRuleRepository.save(rule));
    }

    @Transactional
    public void deleteRule(Long id) {
        BusinessRule rule = findRuleOrThrow(id);
        businessRuleRepository.delete(rule);
    }

    @Transactional
    public BusinessRuleResponse activateRule(Long id) {
        BusinessRule rule = findRuleOrThrow(id);
        rule.setActive(true);
        return BusinessRuleResponse.fromEntity(businessRuleRepository.save(rule));
    }

    @Transactional
    public BusinessRuleResponse deactivateRule(Long id) {
        BusinessRule rule = findRuleOrThrow(id);
        rule.setActive(false);
        return BusinessRuleResponse.fromEntity(businessRuleRepository.save(rule));
    }

    private BusinessRule findRuleOrThrow(Long id) {
        return businessRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business rule not found with id: " + id));
    }
}
