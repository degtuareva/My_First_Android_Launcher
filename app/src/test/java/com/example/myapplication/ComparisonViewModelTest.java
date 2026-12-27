package com.example.myapplication;

import static org.mockito.Mockito.verify;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.Observer;

import com.example.myapplication.domain.calculator.PaymentType;
import com.example.myapplication.ui.viewmodel.ComparisonViewModel;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ComparisonViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private ComparisonViewModel viewModel;

    @Mock
    private Observer<String> resultObserver;

    @Mock
    private Observer<String> errorObserver;

    @Before
    public void setUp() {
        viewModel = new ComparisonViewModel();
        viewModel.getComparisonResult().observeForever(resultObserver);
        viewModel.getErrorMessage().observeForever(errorObserver);
    }

    @Test
    public void compare_validData_returnsResult() {
        viewModel.compare("500000", "36", "18.5", PaymentType.ANNUITY,
                "500000", "24", "15.0", PaymentType.DIFFERENTIAL);

        verify(resultObserver).onChanged(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    public void compare_invalidNumber_returnsError() {
        viewModel.compare("abc", "36", "18.5", PaymentType.ANNUITY,
                "500000", "24", "15.0", PaymentType.DIFFERENTIAL);

        verify(errorObserver).onChanged("Ошибка ввода: проверьте числа");
    }
}