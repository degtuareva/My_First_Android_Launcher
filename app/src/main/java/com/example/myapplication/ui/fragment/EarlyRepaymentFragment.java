package com.example.myapplication.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.myapplication.ui.viewmodel.EarlyRepaymentViewModel;
import com.example.myapplication.R;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class EarlyRepaymentFragment extends Fragment {

    private EditText etDebt, etPayment, etMonth;
    private TextView tvResult;
    private EarlyRepaymentViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_early_repayment, container, false);

        // Инициализация ViewModel
        viewModel = new ViewModelProvider(this).get(EarlyRepaymentViewModel.class);

        // Находим элементы
        etDebt = view.findViewById(R.id.etEarlyRemainingDebt);
        etPayment = view.findViewById(R.id.etEarlyPayment);
        etMonth = view.findViewById(R.id.etEarlyMonth);
        tvResult = view.findViewById(R.id.tvEarlyResult);
        Button btnCalculate = view.findViewById(R.id.btnCalculateEarly);

        // Кнопка "Рассчитать"
        btnCalculate.setOnClickListener(v -> {
            String debtStr = etDebt.getText().toString();
            String paymentStr = etPayment.getText().toString();
            String monthStr = etMonth.getText().toString();

            if (debtStr.isEmpty() || paymentStr.isEmpty() || monthStr.isEmpty()) {
                Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }

            tvResult.setText("Загрузка...");
            viewModel.calculate(debtStr, paymentStr, monthStr);
        });

        // Наблюдаем за результатом
        viewModel.getResult().observe(getViewLifecycleOwner(), response -> {
            if (response != null) {
                String result = "Экономия: " + response.getInterestSaved() + " ₽\n" +
                        "Сэкономлено месяцев: " + response.getMonthsSaved();
                tvResult.setText(result);
            }
        });

        // Наблюдаем за ошибками
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                tvResult.setText(error);
            }
        });

        // Наблюдаем за загрузкой
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading != null && isLoading) {
                tvResult.setText("Загрузка...");
            }
        });

        return view;
    }
}