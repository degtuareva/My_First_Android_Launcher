package com.example.myapplication.domain;

import com.example.myapplication.calculator.CreditRequest;
import com.example.myapplication.calculator.CreditSchedule;
import com.example.myapplication.data.CreditRepository;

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