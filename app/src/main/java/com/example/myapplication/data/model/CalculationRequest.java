package com.example.myapplication.data.model;

public class CalculationRequest {
    private String amount;
    private String termMonths;
    private String annualRete;
    private String paymentType;

    public CalculationRequest(String amount, String termMonths, String annualRete, String paymentType) {
        this.amount = amount;
        this.termMonths = termMonths;
        this.annualRete = annualRete;
        this.paymentType = paymentType;
    }

    public String getAmount() {
        return amount;
    }

    public String getTermMonths() {
        return termMonths;
    }

    public String getAnnualRete() {
        return annualRete;
    }

    public String getPaymentType() {
        return paymentType;
    }
}
