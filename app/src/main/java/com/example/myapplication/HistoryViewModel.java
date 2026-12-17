package com.example.myapplication;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.myapplication.data.CreditRepository;
import com.example.myapplication.database.CalculationEntity;
import java.util.List;
import javax.inject.Inject;
import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class HistoryViewModel extends ViewModel {

    private final MutableLiveData<List<CalculationEntity>> historyList = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isEmpty = new MutableLiveData<>();
    private final CreditRepository repository;

    @Inject
    public HistoryViewModel(CreditRepository repository) {
        this.repository = repository;
    }

    public LiveData<List<CalculationEntity>> getHistoryList() { return historyList; }
    public LiveData<Boolean> getIsEmpty() { return isEmpty; }

    public void loadHistory() {
        List<CalculationEntity> localHistory = repository.getHistory();
        historyList.setValue(localHistory);
        isEmpty.setValue(localHistory.isEmpty());
    }

    public void deleteCalculation(CalculationEntity item) {
        repository.deleteCalculation(item);
        loadHistory();
    }
}