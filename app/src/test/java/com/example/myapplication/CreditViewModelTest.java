package com.example.myapplication;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.Observer;

import com.example.myapplication.domain.calculator.CreditRequest;
import com.example.myapplication.domain.calculator.CreditSchedule;
import com.example.myapplication.domain.calculator.PaymentType;
import com.example.myapplication.data.repository.CreditRepository;
import com.example.myapplication.ui.viewmodel.CreditViewModel;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class CreditViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    @Mock
    private CreditRepository repository;

    @Mock
    private Observer<CreditSchedule> scheduleObserver;

    @Mock
    private Observer<String> errorObserver;

    private CreditViewModel viewModel;

    @Before
    public void setUp() {
        viewModel = new CreditViewModel(repository);
        viewModel.getScheduleResult().observeForever(scheduleObserver);
        viewModel.getErrorMessage().observeForever(errorObserver);
    }

    @Test
    public void calculate_validData_returnsSchedule() {
        CreditSchedule expectedSchedule = mock(CreditSchedule.class); // или нужный конструктор / mock(CreditSchedule.class)
        when(repository.calculateLocal(any(CreditRequest.class))).thenReturn(expectedSchedule);

        viewModel.calculate("500000", "36", "18.5", PaymentType.ANNUITY);

        verify(scheduleObserver).onChanged(expectedSchedule);
    }

    @Test
    public void calculate_zeroAmount_returnsError() {
        viewModel.calculate("0", "36", "18.5", PaymentType.ANNUITY);

        verify(errorObserver).onChanged("Сумма должна быть больше нуля");
    }

    @Test
    public void calculate_invalidNumber_returnsError() {
        viewModel.calculate("abc", "36", "18.5", PaymentType.ANNUITY);

        verify(errorObserver).onChanged("Ошибка ввода: проверьте числа");
    }
}