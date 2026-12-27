package com.example.myapplication.data.repository;

import com.example.myapplication.domain.calculator.CreditRequest;
import com.example.myapplication.domain.calculator.CreditSchedule;
import com.example.myapplication.data.database.CalculationEntity;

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