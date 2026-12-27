package com.example.myapplication.domain.usecase;

import com.example.myapplication.domain.calculator.CreditRequest;
import com.example.myapplication.domain.calculator.CreditSchedule;
import com.example.myapplication.data.repository.CreditRepository;

public class CalculateCreditUseCase {

    private final CreditRepository repository;

    public CalculateCreditUseCase(CreditRepository repository) {
        this.repository = repository;
    }

    /**
     * Выполняет расчёт кредита.
     * В будущем здесь можно добавить валидацию, логирование и т.д.
     */
    public CreditSchedule execute(CreditRequest request) {
        return repository.calculateLocal(request);
    }
}