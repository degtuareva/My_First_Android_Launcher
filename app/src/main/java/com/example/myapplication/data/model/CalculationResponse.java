package com.example.myapplication.data.model;

import com.example.myapplication.calculator.PaymentType;

import java.util.List;

public class CalculationResponse {
    private String totalInterest;
    private String totalPayment;
    private List<PaymentItem> payments;

    public String getTotalInterest() {
        return totalInterest;
    }

    public String getTotalPayment() {
        return totalPayment;
    }

    public List<PaymentItem> getPayments() {
        return payments;
    }
  public static class PaymentItem{
        private int month;
        private String principal;
        private String interest;
        private String totalPayment;
        private String remainingDebt;

      public int getMonth() {
          return month;
      }

      public String getPrincipal() {
          return principal;
      }

      public String getInterest() {
          return interest;
      }

      public String getTotalPayment() {
          return totalPayment;
      }

      public String getRemainingDebt() {
          return remainingDebt;
      }
  }

}
