package com.loan.engine.config;

import com.loan.engine.entity.*;
import com.loan.engine.repository.BusinessRuleRepository;
import com.loan.engine.repository.LoanApplicationRepository;
import com.loan.engine.repository.UserRepository;
import com.loan.engine.rules.RuleCodes;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BusinessRuleRepository businessRuleRepository;
    private final LoanApplicationRepository loanApplicationRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    @Value("${app.seed.admin-email:admin@loanengine.com}")
    private String adminEmail;

    @Value("${app.seed.admin-password:Admin@12345}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }
        seedUsers();
        seedBusinessRules();
        seedLoanApplications();
    }

    private void seedUsers() {
        if (!userRepository.existsByEmail(adminEmail)) {
            userRepository.save(User.builder()
                    .fullName("System Administrator")
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .role(Role.ADMIN)
                    .build());
        }

        if (!userRepository.existsByEmail("officer@loanengine.com")) {
            userRepository.save(User.builder()
                    .fullName("Jordan Pierce")
                    .email("officer@loanengine.com")
                    .password(passwordEncoder.encode("Officer@12345"))
                    .role(Role.LOAN_OFFICER)
                    .build());
        }

        if (!userRepository.existsByEmail("applicant@loanengine.com")) {
            userRepository.save(User.builder()
                    .fullName("Morgan Reilly")
                    .email("applicant@loanengine.com")
                    .password(passwordEncoder.encode("Applicant@12345"))
                    .role(Role.APPLICANT)
                    .build());
        }
    }

    private void seedBusinessRules() {
        seedRule(RuleCodes.MIN_CREDIT_SCORE, "Minimum Credit Score", RuleType.REJECTION,
                RuleCodes.DEFAULT_MIN_CREDIT_SCORE, null,
                "Applications with a credit score below this value are automatically rejected");

        seedRule(RuleCodes.MIN_ANNUAL_INCOME, "Minimum Annual Income", RuleType.MANUAL_REVIEW,
                RuleCodes.DEFAULT_MIN_ANNUAL_INCOME, null,
                "Applications with an annual income below this value are sent to manual review");

        seedRule(RuleCodes.MAX_DEBT_TO_INCOME, "Maximum Debt-to-Income Ratio", RuleType.REJECTION,
                null, RuleCodes.DEFAULT_MAX_DEBT_TO_INCOME,
                "Applications with a debt-to-income ratio above this value are automatically rejected");

        seedRule(RuleCodes.MAX_LOAN_TO_INCOME_MULTIPLE, "Maximum Loan-to-Income Multiple", RuleType.MANUAL_REVIEW,
                null, RuleCodes.DEFAULT_MAX_LOAN_TO_INCOME_MULTIPLE,
                "Applications requesting a loan amount above this multiple of annual income are sent to manual review");

        seedRule(RuleCodes.AUTO_APPROVE_MIN_CREDIT_SCORE, "Auto-Approval Minimum Credit Score", RuleType.AUTO_APPROVAL,
                RuleCodes.DEFAULT_AUTO_APPROVE_MIN_CREDIT_SCORE, null,
                "Minimum credit score required to qualify for automatic approval");

        seedRule(RuleCodes.AUTO_APPROVE_MIN_INCOME, "Auto-Approval Minimum Income", RuleType.AUTO_APPROVAL,
                RuleCodes.DEFAULT_AUTO_APPROVE_MIN_INCOME, null,
                "Minimum annual income required to qualify for automatic approval");

        seedRule(RuleCodes.AUTO_APPROVE_MAX_DTI, "Auto-Approval Maximum Debt-to-Income Ratio", RuleType.AUTO_APPROVAL,
                null, RuleCodes.DEFAULT_AUTO_APPROVE_MAX_DTI,
                "Maximum debt-to-income ratio allowed to qualify for automatic approval");

        seedRule(RuleCodes.AUTO_APPROVE_MAX_LOAN_TO_INCOME_MULTIPLE, "Auto-Approval Maximum Loan-to-Income Multiple", RuleType.AUTO_APPROVAL,
                null, RuleCodes.DEFAULT_AUTO_APPROVE_MAX_LOAN_TO_INCOME_MULTIPLE,
                "Maximum loan-to-income multiple allowed to qualify for automatic approval");
    }

    private void seedRule(String code, String name, RuleType type, BigDecimal minValue, BigDecimal maxValue, String description) {
        if (businessRuleRepository.existsByRuleCode(code)) {
            return;
        }
        businessRuleRepository.save(BusinessRule.builder()
                .ruleName(name)
                .ruleCode(code)
                .ruleDescription(description)
                .ruleType(type)
                .minValue(minValue)
                .maxValue(maxValue)
                .active(true)
                .build());
    }

    private void seedLoanApplications() {
        if (loanApplicationRepository.count() > 0) {
            return;
        }

        loanApplicationRepository.save(LoanApplication.builder()
                .applicationNumber("LN-SEED-0001")
                .applicantName("Avery Coleman")
                .email("avery.coleman@example.com")
                .phone("555-010-1001")
                .dateOfBirth(LocalDate.of(1988, 4, 12))
                .employmentStatus(EmploymentStatus.EMPLOYED)
                .annualIncome(new BigDecimal("82000.00"))
                .creditScore(745)
                .loanAmount(new BigDecimal("20000.00"))
                .loanPurpose(LoanPurpose.AUTO)
                .loanTermMonths(48)
                .existingDebt(new BigDecimal("9000.00"))
                .status(ApplicationStatus.SUBMITTED)
                .build());

        loanApplicationRepository.save(LoanApplication.builder()
                .applicationNumber("LN-SEED-0002")
                .applicantName("Riley Hudson")
                .email("riley.hudson@example.com")
                .phone("555-010-1002")
                .dateOfBirth(LocalDate.of(1995, 9, 3))
                .employmentStatus(EmploymentStatus.SELF_EMPLOYED)
                .annualIncome(new BigDecimal("28000.00"))
                .creditScore(640)
                .loanAmount(new BigDecimal("15000.00"))
                .loanPurpose(LoanPurpose.PERSONAL)
                .loanTermMonths(36)
                .existingDebt(new BigDecimal("5000.00"))
                .status(ApplicationStatus.SUBMITTED)
                .build());

        loanApplicationRepository.save(LoanApplication.builder()
                .applicationNumber("LN-SEED-0003")
                .applicantName("Casey Brennan")
                .email("casey.brennan@example.com")
                .phone("555-010-1003")
                .dateOfBirth(LocalDate.of(1979, 1, 22))
                .employmentStatus(EmploymentStatus.UNEMPLOYED)
                .annualIncome(new BigDecimal("18000.00"))
                .creditScore(560)
                .loanAmount(new BigDecimal("12000.00"))
                .loanPurpose(LoanPurpose.DEBT_CONSOLIDATION)
                .loanTermMonths(24)
                .existingDebt(new BigDecimal("11000.00"))
                .status(ApplicationStatus.SUBMITTED)
                .build());
    }
}
