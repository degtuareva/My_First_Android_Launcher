package com.example.myapplication.data;

import android.content.Context;

import com.example.myapplication.calculator.AnnuityPaymentCalculator;
import com.example.myapplication.calculator.CreditRequest;
import com.example.myapplication.calculator.CreditSchedule;
import com.example.myapplication.calculator.DifferentialPaymentCalculator;
import com.example.myapplication.calculator.PaymentCalculator;
import com.example.myapplication.calculator.PaymentCalculatorFactory;
import com.example.myapplication.database.AppDatabase;
import com.example.myapplication.database.CalculationEntity;

import java.util.List;

public class CreditRepositoryImpl implements CreditRepository {

    private final Context context;

    private final AppDatabase db;
    private final PaymentCalculatorFactory factory;

    // Конструктор принимает AppDatabase (Hilt сам его передаст)
    public CreditRepositoryImpl(Context context, AppDatabase db) {
        this.context = context;
        this.db = db;
        this.factory = new PaymentCalculatorFactory(
                new AnnuityPaymentCalculator(),
                new DifferentialPaymentCalculator()
        );
    }

    @Override
    public List<CalculationEntity> getHistory() {
        // Пока берём только из Room (локально)
        // Позже можно добавить логику: если есть интернет — тянуть с сервера
        return db.calculationDao().getAllCalculations();
    }

    @Override
    public void deleteCalculation(CalculationEntity item) {
        db.calculationDao().delete(item);
    }

    @Override
    public void saveCalculation(CalculationEntity entity) {
        db.calculationDao().insert(entity);
    }

    @Override
    public CreditSchedule calculateLocal(CreditRequest request) {
        PaymentCalculator calculator = factory.getCalculator(request.getPaymentType());
        return calculator.calculate(request);
    }

    @Override
    public String getJwtToken() {
        return context.getSharedPreferences("user",Context.MODE_PRIVATE)
                .getString("jwt_token",null);
    }
}