package com.example.myapplication.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.myapplication.ui.viewmodel.ComparisonViewModel;
import com.example.myapplication.R;
import com.example.myapplication.domain.calculator.PaymentType;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ComparisonFragment extends Fragment {

    private EditText etAmount1, etTerm1, etRate1;
    private EditText etAmount2, etTerm2, etRate2;
    private TextView tvResult;
    private Spinner spinnerType1, spinnerType2;
    private ComparisonViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_comparison, container, false);

        viewModel = new ViewModelProvider(this).get(ComparisonViewModel.class);

        // Находим поля
        etAmount1 = view.findViewById(R.id.etAmount1);
        etTerm1 = view.findViewById(R.id.etTerm1);
        etRate1 = view.findViewById(R.id.etRate1);
        etAmount2 = view.findViewById(R.id.etAmount2);
        etTerm2 = view.findViewById(R.id.etTerm2);
        etRate2 = view.findViewById(R.id.etRate2);
        tvResult = view.findViewById(R.id.tvComparisonResult);
        Button btnCompare = view.findViewById(R.id.btnCompare);

        // Показываем заглушку, пока нет результата
        View emptyState = view.findViewById(R.id.emptyStateComparison);
        emptyState.setVisibility(View.VISIBLE);

        // Spinner'ы
        spinnerType1 = view.findViewById(R.id.spinnerType1);
        spinnerType2 = view.findViewById(R.id.spinnerType2);
        String[] types = {"Аннуитетный", "Дифференцированный"};
        ArrayAdapter<String> adapter1 = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, types);
        adapter1.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType1.setAdapter(adapter1);

        ArrayAdapter<String> adapter2 = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, types);
        adapter2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType2.setAdapter(adapter2);

        // Кнопка "Сравнить"
        btnCompare.setOnClickListener(v -> {
            String amount1Str = etAmount1.getText().toString().replace(",", ".");
            String term1Str = etTerm1.getText().toString();
            String rate1Str = etRate1.getText().toString().replace(",", ".");
            String amount2Str = etAmount2.getText().toString().replace(",", ".");
            String term2Str = etTerm2.getText().toString();
            String rate2Str = etRate2.getText().toString().replace(",", ".");

            if (amount1Str.isEmpty() || term1Str.isEmpty() || rate1Str.isEmpty() ||
                    amount2Str.isEmpty() || term2Str.isEmpty() || rate2Str.isEmpty()) {
                tvResult.setText("Заполните все поля");
                return;
            }

            PaymentType type1 = (spinnerType1.getSelectedItemPosition() == 0) ? PaymentType.ANNUITY : PaymentType.DIFFERENTIAL;
            PaymentType type2 = (spinnerType2.getSelectedItemPosition() == 0) ? PaymentType.ANNUITY : PaymentType.DIFFERENTIAL;

            viewModel.compare(amount1Str, term1Str, rate1Str, type1,
                    amount2Str, term2Str, rate2Str, type2);
        });

        // Наблюдаем за результатом
        viewModel.getComparisonResult().observe(getViewLifecycleOwner(), result -> {
            if (result != null) {
                tvResult.setText(result);
                view.findViewById(R.id.emptyStateComparison).setVisibility(View.GONE);
            }
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null) tvResult.setText(error);
        });

        return view;
    }
}