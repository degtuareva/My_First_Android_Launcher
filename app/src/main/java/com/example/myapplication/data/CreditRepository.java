package com.example.myapplication.data;

import com.example.myapplication.calculator.CreditRequest;
import com.example.myapplication.calculator.CreditSchedule;
import com.example.myapplication.database.CalculationEntity;

import java.util.List;

public interface CreditRepository {
    // История
    List<CalculationEntity> getHistory();
    void deleteCalculation(CalculationEntity item);
    void saveCalculation(CalculationEntity entity);

    // Расчёт (локально)
    CreditSchedule calculateLocal(CreditRequest request);
    String getJwtToken();
}