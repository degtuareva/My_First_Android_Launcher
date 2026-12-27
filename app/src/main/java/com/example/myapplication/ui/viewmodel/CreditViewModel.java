package com.example.myapplication.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.myapplication.domain.calculator.CreditRequest;
import com.example.myapplication.domain.calculator.CreditSchedule;
import com.example.myapplication.domain.calculator.PaymentType;
import com.example.myapplication.data.repository.CreditRepository;
import java.math.BigDecimal;
import javax.inject.Inject;
import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class CreditViewModel extends ViewModel {

    private final MutableLiveData<CreditSchedule> scheduleResult = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final CreditRepository repository;

    @Inject
    public CreditViewModel(CreditRepository repository) {
        this.repository = repository;
    }

    public LiveData<CreditSchedule> getScheduleResult() { return scheduleResult; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    public void calculate(String amountStr, String termStr, String rateStr, PaymentType paymentType) {
        try {
            BigDecimal amount = new BigDecimal(amountStr);
            int termMonths = Integer.parseInt(termStr);
            BigDecimal rate = new BigDecimal(rateStr);

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                errorMessage.setValue("Сумма должна быть больше нуля");
                return;
            }

            CreditRequest request = new CreditRequest(amount, termMonths, rate, paymentType);
            CreditSchedule schedule = repository.calculateLocal(request);
            scheduleResult.setValue(schedule);
        } catch (NumberFormatException e) {
            errorMessage.setValue("Ошибка ввода: проверьте числа");
        } catch (Exception e) {
            errorMessage.setValue("Ошибка: " + e.getMessage());
        }
    }
}