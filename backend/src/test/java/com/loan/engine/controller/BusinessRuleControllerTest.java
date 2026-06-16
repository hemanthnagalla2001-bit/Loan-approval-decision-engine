package com.loan.engine.controller;

import com.loan.engine.dto.rule.BusinessRuleResponse;
import com.loan.engine.entity.RuleType;
import com.loan.engine.service.BusinessRuleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BusinessRuleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BusinessRuleService businessRuleService;

    @Test
    @WithMockUser(username = "admin@loanengine.com", roles = "ADMIN")
    void adminCanListBusinessRules() throws Exception {
        BusinessRuleResponse rule = BusinessRuleResponse.builder()
                .id(1L)
                .ruleName("Minimum Credit Score")
                .ruleCode("MIN_CREDIT_SCORE")
                .ruleType(RuleType.REJECTION)
                .minValue(new BigDecimal("600"))
                .active(true)
                .build();
        when(businessRuleService.getAllRules()).thenReturn(List.of(rule));

        mockMvc.perform(get("/api/business-rules"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "applicant@example.com", roles = "APPLICANT")
    void applicantCannotAccessBusinessRules() throws Exception {
        mockMvc.perform(get("/api/business-rules"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticatedRequestIsRejected() throws Exception {
        mockMvc.perform(get("/api/business-rules"))
                .andExpect(status().isUnauthorized());
    }
}
