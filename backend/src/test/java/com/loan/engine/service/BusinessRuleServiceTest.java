package com.loan.engine.service;

import com.loan.engine.dto.rule.BusinessRuleRequest;
import com.loan.engine.dto.rule.BusinessRuleResponse;
import com.loan.engine.entity.BusinessRule;
import com.loan.engine.entity.RuleType;
import com.loan.engine.exception.DuplicateResourceException;
import com.loan.engine.exception.ResourceNotFoundException;
import com.loan.engine.repository.BusinessRuleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BusinessRuleServiceTest {

    @Mock
    private BusinessRuleRepository businessRuleRepository;

    @InjectMocks
    private BusinessRuleService businessRuleService;

    private BusinessRuleRequest buildRequest() {
        BusinessRuleRequest request = new BusinessRuleRequest();
        request.setRuleName("Minimum Credit Score");
        request.setRuleCode("MIN_CREDIT_SCORE");
        request.setRuleDescription("Rejects applications below the minimum credit score");
        request.setRuleType(RuleType.REJECTION);
        request.setMinValue(new BigDecimal("600"));
        request.setActive(true);
        return request;
    }

    @Test
    void createsRuleWhenCodeIsUnique() {
        BusinessRuleRequest request = buildRequest();
        when(businessRuleRepository.existsByRuleCode("MIN_CREDIT_SCORE")).thenReturn(false);
        when(businessRuleRepository.save(any(BusinessRule.class))).thenAnswer(invocation -> {
            BusinessRule rule = invocation.getArgument(0);
            rule.setId(1L);
            return rule;
        });

        BusinessRuleResponse response = businessRuleService.createRule(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getRuleCode()).isEqualTo("MIN_CREDIT_SCORE");
        assertThat(response.isActive()).isTrue();
    }

    @Test
    void throwsWhenCreatingRuleWithDuplicateCode() {
        BusinessRuleRequest request = buildRequest();
        when(businessRuleRepository.existsByRuleCode("MIN_CREDIT_SCORE")).thenReturn(true);

        assertThatThrownBy(() -> businessRuleService.createRule(request))
                .isInstanceOf(DuplicateResourceException.class);

        verify(businessRuleRepository, never()).save(any());
    }

    @Test
    void activatesRule() {
        BusinessRule rule = BusinessRule.builder().id(5L).ruleCode("MIN_CREDIT_SCORE").active(false).build();
        when(businessRuleRepository.findById(5L)).thenReturn(Optional.of(rule));
        when(businessRuleRepository.save(any(BusinessRule.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BusinessRuleResponse response = businessRuleService.activateRule(5L);

        assertThat(response.isActive()).isTrue();
    }

    @Test
    void deactivatesRule() {
        BusinessRule rule = BusinessRule.builder().id(5L).ruleCode("MIN_CREDIT_SCORE").active(true).build();
        when(businessRuleRepository.findById(5L)).thenReturn(Optional.of(rule));
        when(businessRuleRepository.save(any(BusinessRule.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BusinessRuleResponse response = businessRuleService.deactivateRule(5L);

        assertThat(response.isActive()).isFalse();
    }

    @Test
    void throwsWhenRuleNotFound() {
        when(businessRuleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> businessRuleService.getRuleById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
