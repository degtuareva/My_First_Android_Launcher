package com.example.myapplication;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.calculator.CreditSchedule;
import com.example.myapplication.calculator.PaymentType;
import com.example.myapplication.database.AppDatabase;
import com.example.myapplication.database.CalculationEntity;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class CalculatorFragment extends Fragment {

    private EditText etAmount, etTerm, etRate;
    private TextView tvResult;
    private Spinner spinnerType;
    private RecyclerView recyclerView;
    private PaymentAdapter adapter;
    private AppDatabase db;
    private CreditViewModel viewModel;
    private LineChart lineChart;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // 1. Надуваем разметку Fragment'а
        View view = inflater.inflate(R.layout.fragment_calculator, container, false);

        // 2. Инициализация базы и ViewModel
        db = AppDatabase.getInstance(requireContext());
        viewModel = new ViewModelProvider(this).get(CreditViewModel.class);

        // 3. Находим элементы (через view, а не через findViewById!)
        etAmount = view.findViewById(R.id.etAmount);
        etTerm = view.findViewById(R.id.etTerm);
        etRate = view.findViewById(R.id.etRate);
        tvResult = view.findViewById(R.id.tvResult);
        spinnerType = view.findViewById(R.id.spinnerType);
        lineChart = view.findViewById(R.id.lineChart); // если график уже добавлен

        // 4. RecyclerView
        recyclerView = view.findViewById(R.id.recyclerViewPayments);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new PaymentAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        // 5. Spinner
        String[] types = {"Аннуитетный", "Дифференцированный"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, types);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(spinnerAdapter);

        // 6. Кнопка "Рассчитать"
        Button btnCalculate = view.findViewById(R.id.btnCalculate);
        btnCalculate.setOnClickListener(v -> {
            String amountStr = etAmount.getText().toString().replace(",", ".");
            String termStr = etTerm.getText().toString();
            String rateStr = etRate.getText().toString().replace(",", ".");

            if (amountStr.isEmpty() || termStr.isEmpty() || rateStr.isEmpty()) {
                tvResult.setText("ЗАПОЛНИТЕ ВСЕ ПОЛЯ!");
                return;
            }

            PaymentType paymentType = (spinnerType.getSelectedItemPosition() == 0)
                    ? PaymentType.ANNUITY
                    : PaymentType.DIFFERENTIAL;

            viewModel.calculate(amountStr, termStr, rateStr, paymentType);
        });

        // 7. Наблюдаем за результатом
        viewModel.getScheduleResult().observe(getViewLifecycleOwner(), schedule -> {
            if (schedule != null) {
                displayResult(schedule);
            }
        });
        // Кнопка перехода на экран Досрочного погашения
        Button btnGoToEarly = view.findViewById(R.id.btnGoToEarly);
        btnGoToEarly.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new EarlyRepaymentFragment())
                    .commit();
        });

        // 8. Наблюдаем за ошибками
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                tvResult.setText(error);
            }
        });

        return view;
    }

    private void displayResult(CreditSchedule schedule) {
        java.text.NumberFormat format = java.text.NumberFormat.getInstance(
                new java.util.Locale("ru", "RU")
        );
        format.setMaximumFractionDigits(2);
        format.setMinimumFractionDigits(2);

        String resultText = "Переплата: " + format.format(schedule.getTotalInterest()) + " ₽\n" +
                "Общая сумма: " + format.format(schedule.getTotalPayment()) + " ₽";
        tvResult.setText(resultText);

        adapter.updateData(schedule.getPayments());

        // Анимация появления таблицы
        recyclerView.setAlpha(0f);
        recyclerView.setTranslationY(100f);
        recyclerView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(500)
                .start();
        // Сохраняем в базу
        CalculationEntity entity = new CalculationEntity(
                etAmount.getText().toString(),
                Integer.parseInt(etTerm.getText().toString()),
                etRate.getText().toString(),
                (spinnerType.getSelectedItemPosition() == 0) ? "ANNUITY" : "DIFFERENTIAL",
                System.currentTimeMillis()
        );
        db.calculationDao().insert(entity);

        // Прячем клавиатуру
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) requireActivity().getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(tvResult.getWindowToken(), 0);

        // Обновляем график
        if (lineChart != null) {
            displayChart(schedule);
        }        // Анимация появления графика
        if (lineChart != null) {
            lineChart.setAlpha(0f);
            lineChart.setTranslationY(100f);
            lineChart.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(600)
                    .start();
        }
    }

    private void displayChart(CreditSchedule schedule) {
        List<Entry> entries = new ArrayList<>();
        List<String> months = new ArrayList<>();

        for (int i = 0; i < schedule.getPayments().size(); i++) {
            float remainingDebt = schedule.getPayments().get(i).getRemainingDebt().floatValue();
            entries.add(new Entry(i, remainingDebt));
            months.add(String.valueOf(i + 1));
        }

        LineDataSet dataSet = new LineDataSet(entries, "Остаток долга");
        // Получаем цвет из темы (или задаём свои для тёмной/светлой)
        boolean isDark = (getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;

        int lineColor = isDark ? 0xFF66BB6A : 0xFF2E7D32; // Светло-зелёный в тёмной, тёмно-зелёный в светлой

        dataSet.setColor(lineColor);
        dataSet.setCircleColor(lineColor);
        dataSet.setFillColor(lineColor);
        lineChart.getXAxis().setTextColor(isDark ? 0xFFE0E0E0 : 0xFF333333);
        lineChart.getAxisLeft().setTextColor(isDark ? 0xFFE0E0E0 : 0xFF333333);

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(months));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        lineChart.getAxisRight().setEnabled(false);
        lineChart.animateY(1000);
        lineChart.invalidate();
    }
}