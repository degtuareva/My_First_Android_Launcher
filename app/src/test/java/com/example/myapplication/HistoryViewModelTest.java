package com.example.myapplication;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.Observer;

import com.example.myapplication.data.repository.CreditRepository;
import com.example.myapplication.data.database.CalculationEntity;
import com.example.myapplication.ui.viewmodel.HistoryViewModel;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class HistoryViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    @Mock
    private CreditRepository repository;

    @Mock
    private Observer<List<CalculationEntity>> historyObserver;

    @Mock
    private Observer<Boolean> isEmptyObserver;

    private HistoryViewModel viewModel;

    @Before
    public void setUp() {
        // Токен = null, чтобы не уходить в сеть (RetrofitClient не вызывается)
        when(repository.getJwtToken()).thenReturn(null);

        viewModel = new HistoryViewModel(repository);
        viewModel.getHistoryList().observeForever(historyObserver);
        viewModel.getIsEmpty().observeForever(isEmptyObserver);
    }

    @Test
    public void loadHistory_nonEmpty_returnsList() {
        CalculationEntity item = new CalculationEntity("500000", 36, "18.5", "ANNUITY", System.currentTimeMillis());
        List<CalculationEntity> list = Collections.singletonList(item);
        when(repository.getHistory()).thenReturn(list);

        viewModel.loadHistory();

        verify(historyObserver).onChanged(list);
        verify(isEmptyObserver).onChanged(false);
    }

    @Test
    public void loadHistory_empty_returnsEmpty() {
        when(repository.getHistory()).thenReturn(Collections.emptyList());

        viewModel.loadHistory();

        verify(historyObserver).onChanged(Collections.emptyList());
        verify(isEmptyObserver).onChanged(true);
    }
}