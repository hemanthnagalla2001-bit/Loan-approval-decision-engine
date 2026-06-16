package com.loan.engine.rules;

import java.math.BigDecimal;

public final class RuleCodes {

    private RuleCodes() {
    }

    public static final String MIN_CREDIT_SCORE = "MIN_CREDIT_SCORE";
    public static final String MIN_ANNUAL_INCOME = "MIN_ANNUAL_INCOME";
    public static final String MAX_DEBT_TO_INCOME = "MAX_DEBT_TO_INCOME";
    public static final String MAX_LOAN_TO_INCOME_MULTIPLE = "MAX_LOAN_TO_INCOME_MULTIPLE";
    public static final String AUTO_APPROVE_MIN_CREDIT_SCORE = "AUTO_APPROVE_MIN_CREDIT_SCORE";
    public static final String AUTO_APPROVE_MIN_INCOME = "AUTO_APPROVE_MIN_INCOME";
    public static final String AUTO_APPROVE_MAX_DTI = "AUTO_APPROVE_MAX_DTI";
    public static final String AUTO_APPROVE_MAX_LOAN_TO_INCOME_MULTIPLE = "AUTO_APPROVE_MAX_LOAN_TO_INCOME_MULTIPLE";

    public static final BigDecimal DEFAULT_MIN_CREDIT_SCORE = new BigDecimal("600");
    public static final BigDecimal DEFAULT_MIN_ANNUAL_INCOME = new BigDecimal("35000");
    public static final BigDecimal DEFAULT_MAX_DEBT_TO_INCOME = new BigDecimal("0.45");
    public static final BigDecimal DEFAULT_MAX_LOAN_TO_INCOME_MULTIPLE = new BigDecimal("5");
    public static final BigDecimal DEFAULT_AUTO_APPROVE_MIN_CREDIT_SCORE = new BigDecimal("720");
    public static final BigDecimal DEFAULT_AUTO_APPROVE_MIN_INCOME = new BigDecimal("60000");
    public static final BigDecimal DEFAULT_AUTO_APPROVE_MAX_DTI = new BigDecimal("0.35");
    public static final BigDecimal DEFAULT_AUTO_APPROVE_MAX_LOAN_TO_INCOME_MULTIPLE = new BigDecimal("4");
}
