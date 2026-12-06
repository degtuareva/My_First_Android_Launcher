package com.example.myapplication.data.model;

import java.math.BigDecimal;

public class EarlyRepaymentResponse {
    // Ваш сервер возвращает сложный объект, но для примера возьмем ключевые поля
    private BigDecimal interestSaved;
    private Integer monthsSaved;
    private BigDecimal updatedMonthlyPayment;

    public BigDecimal getInterestSaved() { return interestSaved; }
    public Integer getMonthsSaved() { return monthsSaved; }
    public BigDecimal getUpdatedMonthlyPayment() { return updatedMonthlyPayment; }
}