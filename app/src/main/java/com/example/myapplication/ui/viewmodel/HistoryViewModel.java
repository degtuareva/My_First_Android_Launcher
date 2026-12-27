package com.example.myapplication.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.myapplication.data.repository.CreditRepository;
import com.example.myapplication.data.model.HistoryResponse;
import com.example.myapplication.data.network.ApiService;
import com.example.myapplication.data.network.RetrofitClient;
import com.example.myapplication.data.database.CalculationEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@HiltViewModel
public class HistoryViewModel extends ViewModel {

    private final MutableLiveData<List<CalculationEntity>> historyList =
            new MutableLiveData<>();
    private final MutableLiveData<Boolean> isEmpty =
            new MutableLiveData<>();
    private final CreditRepository repository;

    @Inject
    public HistoryViewModel(CreditRepository repository) {
        this.repository = repository;
    }

    public LiveData<List<CalculationEntity>> getHistoryList() {
        return historyList;
    }

    public LiveData<Boolean> getIsEmpty() {
        return isEmpty;
    }

    public void loadHistory() {
        // 1. Локальные данные из Room
        List<CalculationEntity> localHistory = repository.getHistory();
        historyList.setValue(localHistory);
        isEmpty.setValue(localHistory.isEmpty());

        // 2. Загрузка с сервера (если есть токен)
        // Теперь токен берём из репозитория, а не из getApplication()
        String token = repository.getJwtToken();
        if (token == null) return;

        ApiService api = RetrofitClient.getApiService();
        api.loadHistory("Bearer " + token).enqueue(new Callback<List<HistoryResponse>>() {
            @Override
            public void onResponse(Call<List<HistoryResponse>> call,
                                   Response<List<HistoryResponse>>
                                           response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<HistoryResponse> serverHistory = response.body();

                    // ВАЖНО: если сервер вернул пустой список — не затираем локальные данные
                    if (serverHistory.isEmpty()) {
                        return;
                    }

                    List<CalculationEntity> entities = new ArrayList<>();
                    for (HistoryResponse item : serverHistory) {
                        String amount = String.valueOf(item.getAmount());
                        String rate = String.valueOf(item.getAnnualRate());
                        int term = item.getTermMonths() != null ? item.getTermMonths() : 0;

                        CalculationEntity entity = new CalculationEntity(
                                amount,
                                term,
                                rate,
                                item.getPaymentType(),
                                parseDate(item.getCreatedAt())
                        );
                        entities.add(entity);
                    }

                    // Сохраняем серверные данные в Room, чтобы они не терялись
                    for (CalculationEntity entity : entities) {
                        repository.saveCalculation(entity);
                    }

                    historyList.setValue(entities);
                    isEmpty.setValue(entities.isEmpty());
                }
            }

            @Override
            public void onFailure(Call<List<HistoryResponse>> call, Throwable t) {
                // Оставляем локальные данные
            }
        });
    }

    public void deleteCalculation(CalculationEntity item) {
        repository.deleteCalculation(item);
        loadHistory();
    }

    // Парсинг даты через SimpleDateFormat (работает на API 24+)
    private long parseDate(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
            Date date = sdf.parse(dateStr);
            return date != null ? date.getTime() : System.currentTimeMillis();
        } catch (Exception e) {
            return System.currentTimeMillis();
        }
    }
}