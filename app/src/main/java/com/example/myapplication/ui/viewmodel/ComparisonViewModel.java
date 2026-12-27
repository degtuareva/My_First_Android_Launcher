package com.example.myapplication.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.myapplication.domain.calculator.AnnuityPaymentCalculator;
import com.example.myapplication.domain.calculator.CreditRequest;
import com.example.myapplication.domain.calculator.CreditSchedule;
import com.example.myapplication.domain.calculator.DifferentialPaymentCalculator;
import com.example.myapplication.domain.calculator.PaymentCalculator;
import com.example.myapplication.domain.calculator.PaymentCalculatorFactory;
import com.example.myapplication.domain.calculator.PaymentType;

import java.math.BigDecimal;

public class ComparisonViewModel extends ViewModel {

    // Фабрика калькуляторов
    private final PaymentCalculatorFactory factory = new PaymentCalculatorFactory(
            new AnnuityPaymentCalculator(),
            new DifferentialPaymentCalculator()
    );

    // LiveData для результата (строка с выводом)
    private final MutableLiveData<String> comparisonResult = new MutableLiveData<>();
    public LiveData<String> getComparisonResult() {
        return comparisonResult;
    }

    // LiveData для ошибки
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    /**
     * Метод сравнения двух кредитов.
     * Вызывается из Activity, когда пользователь нажал "Сравнить".
     */
    public void compare(String amount1Str, String term1Str, String rate1Str, PaymentType type1,
                        String amount2Str, String term2Str, String rate2Str, PaymentType type2) {
        try {
            // Считываем данные для первого варианта
            BigDecimal amount1 = new BigDecimal(amount1Str);
            int term1 = Integer.parseInt(term1Str);
            BigDecimal rate1 = new BigDecimal(rate1Str);

            // Считываем данные для второго варианта
            BigDecimal amount2 = new BigDecimal(amount2Str);
            int term2 = Integer.parseInt(term2Str);
            BigDecimal rate2 = new BigDecimal(rate2Str);

            // Создаем запросы
            CreditRequest request1 = new CreditRequest(amount1, term1, rate1, type1);
            CreditRequest request2 = new CreditRequest(amount2, term2, rate2, type2);

            // Считаем оба варианта
            PaymentCalculator calculator1 = factory.getCalculator(type1);
            CreditSchedule schedule1 = calculator1.calculate(request1);

            PaymentCalculator calculator2 = factory.getCalculator(type2);
            CreditSchedule schedule2 = calculator2.calculate(request2);

            // Сравниваем переплаты
            BigDecimal overpayment1 = schedule1.getTotalInterest();
            BigDecimal overpayment2 = schedule2.getTotalInterest();

            // Формируем результат
            String resultText;
            if (overpayment1.compareTo(overpayment2) < 0) {
                resultText = "Вариант 1 выгоднее!\n" +
                        "Переплата 1: " + overpayment1 + " ₽\n" +
                        "Переплата 2: " + overpayment2 + " ₽";
            } else if (overpayment1.compareTo(overpayment2) > 0) {
                resultText = "Вариант 2 выгоднее!\n" +
                        "Переплата 1: " + overpayment1 + " ₽\n" +
                        "Переплата 2: " + overpayment2 + " ₽";
            } else {
                resultText = "Оба варианта одинаковы по переплате.\n" +
                        "Переплата: " + overpayment1 + " ₽";
            }

            // Отправляем результат в Activity
            comparisonResult.setValue(resultText);

        } catch (NumberFormatException e) {
            errorMessage.setValue("Ошибка ввода: проверьте числа");
        } catch (Exception e) {
            errorMessage.setValue("Ошибка: " + e.getMessage());
        }
    }
}