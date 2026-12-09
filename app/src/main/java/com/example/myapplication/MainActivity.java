package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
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

import java.math.BigDecimal;

public class MainActivity extends AppCompatActivity {

    private EditText etAmount, etTerm, etRate;
    private TextView tvResult;
    private Spinner spinnerType;
    private RecyclerView recyclerView;
    private PaymentAdapter adapter;
    private AppDatabase db;
    private LineChart lineChart;

    private CreditViewModel viewModel; // <-- Наш ViewModel

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Инициализируем базу и ViewModel
        db = AppDatabase.getInstance(this);
        viewModel = new ViewModelProvider(this).get(CreditViewModel.class);

        // 2. Находим элементы
        etAmount = findViewById(R.id.etAmount);
        etTerm = findViewById(R.id.etTerm);
        etRate = findViewById(R.id.etRate);
        tvResult = findViewById(R.id.tvResult);
        spinnerType = findViewById(R.id.spinnerType);

        recyclerView = findViewById(R.id.recyclerViewPayments);
        lineChart = findViewById(R.id.lineChart);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PaymentAdapter(new java.util.ArrayList<>());
        recyclerView.setAdapter(adapter);

        String[] types = {"Аннуитетный", "Дифференцированный"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, types);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(spinnerAdapter);

        // 3. Кнопка "Рассчитать" (просто передает данные в ViewModel)
        Button btnCalculate = findViewById(R.id.btnCalculate);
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

        // 4. НАБЛЮДАЕМ за результатом из ViewModel
        viewModel.getScheduleResult().observe(this, schedule -> {
            if (schedule != null) {
                displayResult(schedule);
            }
        });

        // 5. НАБЛЮДАЕМ за ошибками
        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                tvResult.setText(error);
            }
        });

        // --- НАСТРОЙКА НИЖНЕЙ ПАНЕЛИ НАВИГАЦИИ ---
        com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_history) {
                startActivity(new android.content.Intent(MainActivity.this, HistoryActivity.class));
                return true;
            } else if (id == R.id.nav_compare) {
                startActivity(new android.content.Intent(MainActivity.this, ComparisonActivity.class));
                return true;
            } else if (id == R.id.nav_reminders) {
                startActivity(new android.content.Intent(MainActivity.this, ReminderActivity.class));
                return true;
            }
            // Если нажат "Калькулятор" — ничего не делаем, мы уже тут
            return id == R.id.nav_calculator;
        });
    }

        private void displayChart (CreditSchedule schedule){
            List<Entry> entries = new ArrayList<>();
            List<String> months = new ArrayList<>();

            // Проходим по всем платежам и берем остаток долга
            for (int i = 0; i < schedule.getPayments().size(); i++) {
                float remainingDebt = schedule.getPayments().get(i).getRemainingDebt().floatValue();
                entries.add(new Entry(i, remainingDebt));
                months.add(String.valueOf(i + 1)); // Месяцы (1, 2, 3...)
            }

            // Настраиваем данные
            LineDataSet dataSet = new LineDataSet(entries, "Остаток долга");
            dataSet.setColor(0xFF2E7D32); // Зеленый цвет линии
            dataSet.setLineWidth(2f);
            dataSet.setCircleRadius(4f);
            dataSet.setCircleColor(0xFF2E7D32);
            dataSet.setDrawFilled(true); // Заливка под линией
            dataSet.setFillColor(0xFF2E7D32);
            dataSet.setFillAlpha(50); // Прозрачность заливки

            LineData lineData = new LineData(dataSet);
            lineChart.setData(lineData);

            // Настраиваем оси
            XAxis xAxis = lineChart.getXAxis();
            xAxis.setValueFormatter(new IndexAxisValueFormatter(months));
            xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
            xAxis.setGranularity(1f);
            xAxis.setDrawGridLines(false);

            // Прячем правую ось (она не нужна)
            lineChart.getAxisRight().setEnabled(false);

            // Анимация при появлении
            lineChart.animateY(1000);

            // Обновляем график
            lineChart.invalidate();
        }



    /**
     * Метод для отображения результата (вызывается, когда ViewModel присылает данные)
     */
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
        // Обновляем график
        displayChart(schedule);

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
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(tvResult.getWindowToken(), 0);
    }
}