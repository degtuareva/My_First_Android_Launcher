package com.example.myapplication.domain.calculator;

public interface PaymentCalculator {
    CreditSchedule calculate(CreditRequest request);
}
