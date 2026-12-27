package com.example.myapplication.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.myapplication.data.model.EarlyRepaymentRequest;
import com.example.myapplication.data.model.EarlyRepaymentResponse;
import com.example.myapplication.data.network.ApiService;
import com.example.myapplication.data.network.RetrofitClient;

import java.math.BigDecimal;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EarlyRepaymentViewModel extends ViewModel {

    // LiveData для результата
    private final MutableLiveData<EarlyRepaymentResponse> result = new MutableLiveData<>();
    public LiveData<EarlyRepaymentResponse> getResult() {
        return result;
    }

    // LiveData для ошибки
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    // LiveData для состояния загрузки
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    /**
     * Метод расчёта досрочного погашения.
     * Вызывается из Activity, когда пользователь нажал "Рассчитать".
     */
    public void calculate(String debtStr, String paymentStr, String monthStr) {
        try {
            BigDecimal debt = new BigDecimal(debtStr);
            BigDecimal payment = new BigDecimal(paymentStr);
            int month = Integer.parseInt(monthStr);

            EarlyRepaymentRequest request = new EarlyRepaymentRequest(
                    debt,
                    36, // Срок (для теста, позже можно передавать из MainActivity)
                    BigDecimal.valueOf(18.5), // Ставка (для теста)
                    "ANNUITY",
                    payment,
                    month,
                    "REDUCE_TERM"
            );

            isLoading.setValue(true);

            ApiService api = RetrofitClient.getApiService();
            api.calculateEarlyRepayment("Bearer ", request).enqueue(new Callback<EarlyRepaymentResponse>() {
                @Override
                public void onResponse(Call<EarlyRepaymentResponse> call, Response<EarlyRepaymentResponse> response) {
                    isLoading.setValue(false);
                    if (response.isSuccessful() && response.body() != null) {
                        result.setValue(response.body());
                    } else {
                        errorMessage.setValue("Ошибка сервера: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<EarlyRepaymentResponse> call, Throwable t) {
                    isLoading.setValue(false);
                    errorMessage.setValue("Ошибка сети: " + t.getMessage());
                }
            });

        } catch (Exception e) {
            errorMessage.setValue("Ошибка ввода: проверьте числа");
        }
    }
}