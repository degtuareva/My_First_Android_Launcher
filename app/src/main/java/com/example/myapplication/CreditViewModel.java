package com.example.myapplication;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.myapplication.calculator.AnnuityPaymentCalculator;
import com.example.myapplication.calculator.CreditRequest;
import com.example.myapplication.calculator.CreditSchedule;
import com.example.myapplication.calculator.DifferentialPaymentCalculator;
import com.example.myapplication.calculator.PaymentCalculator;
import com.example.myapplication.calculator.PaymentCalculatorFactory;
import com.example.myapplication.calculator.PaymentType;

import java.math.BigDecimal;

public class CreditViewModel extends ViewModel {

    // Фабрика калькуляторов (создается один раз)
    private final PaymentCalculatorFactory factory = new PaymentCalculatorFactory(
            new AnnuityPaymentCalculator(),
            new DifferentialPaymentCalculator()
    );

    // LiveData для результата (Activity будет "наблюдать" за ним)
    private final MutableLiveData<CreditSchedule> scheduleResult = new MutableLiveData<>();
    public LiveData<CreditSchedule> getScheduleResult() {
        return scheduleResult;
    }

    // LiveData для ошибки
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    /**
     * Метод расчета. Вызывается из Activity.
     */
    public void calculate(String amountStr, String termStr, String rateStr, PaymentType paymentType) {
        try {
            BigDecimal amount = new BigDecimal(amountStr);
            int termMonths = Integer.parseInt(termStr);
            BigDecimal rate = new BigDecimal(rateStr);

            CreditRequest request = new CreditRequest(amount, termMonths, rate, paymentType);

            // Валидация (можно вынести в отдельный класс, но пока оставим тут)
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                errorMessage.setValue("Сумма должна быть больше нуля");
                return;
            }

            PaymentCalculator calculator = factory.getCalculator(paymentType);
            CreditSchedule schedule = calculator.calculate(request);

            // Успех! Отправляем результат в Activity
            scheduleResult.setValue(schedule);

        } catch (NumberFormatException e) {
            errorMessage.setValue("Ошибка ввода: проверьте числа");
        } catch (Exception e) {
            errorMessage.setValue("Ошибка: " + e.getMessage());
        }
    }
}