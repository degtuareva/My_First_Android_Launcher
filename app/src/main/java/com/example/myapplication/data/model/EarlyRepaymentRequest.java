package com.example.myapplication.data.model;

import java.math.BigDecimal;

public class EarlyRepaymentRequest {
    private BigDecimal amount;
    private int termMonths;
    private BigDecimal annualRate;
    private String earlyPaymentType;
    private BigDecimal earlyPayment;
    private  int earlyPaymentMonth;
    private String strategy;

    public EarlyRepaymentRequest(BigDecimal amount, int termMonths, BigDecimal annualRate, String earlyPaymentType, BigDecimal earlyPayment, int earlyPaymentMonth, String strategy) {
        this.amount = amount;
        this.termMonths = termMonths;
        this.annualRate = annualRate;
        this.earlyPaymentType = earlyPaymentType;
        this.earlyPayment = earlyPayment;
        this.earlyPaymentMonth = earlyPaymentMonth;
        this.strategy = strategy;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public int getTermMonths() {
        return termMonths;
    }

    public BigDecimal getAnnualRate() {
        return annualRate;
    }

    public String getEarlyPaymentType() {
        return earlyPaymentType;
    }

    public BigDecimal getEarlyPayment() {
        return earlyPayment;
    }

    public int getEarlyPaymentMonth() {
        return earlyPaymentMonth;
    }

    public String getStrategy() {
        return strategy;
    }
}
