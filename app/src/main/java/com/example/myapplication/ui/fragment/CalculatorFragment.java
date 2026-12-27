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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.domain.calculator.Payment;
import com.example.myapplication.ui.viewmodel.CreditViewModel;
import com.example.myapplication.ui.adapter.PaymentAdapter;
import com.example.myapplication.R;
import com.example.myapplication.domain.calculator.CreditSchedule;
import com.example.myapplication.domain.calculator.PaymentType;
import com.example.myapplication.data.database.AppDatabase;
import com.example.myapplication.data.database.CalculationEntity;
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

    private CreditSchedule lastSchedule; // последний рассчитанный график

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
        // Кнопка экспорта в PDF
        Button btnExportPdf = view.findViewById(R.id.btnExportPdf);
        btnExportPdf.setOnClickListener(v -> {
            if (lastSchedule != null) {
                exportToPdf(lastSchedule);
            } else {
                android.widget.Toast.makeText(requireContext(), "Сначала рассчитайте кредит", android.widget.Toast.LENGTH_SHORT).show();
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
        lastSchedule=schedule;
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
    // Экспорт графика платежей в PDF
    private void exportToPdf(CreditSchedule schedule) {
        try {
            // 1. Создаём PDF-документ (A4: 595x842 пунктов)
            android.graphics.pdf.PdfDocument pdfDocument = new android.graphics.pdf.PdfDocument();
            android.graphics.pdf.PdfDocument.PageInfo pageInfo =
                    new android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create();
            android.graphics.pdf.PdfDocument.Page page = pdfDocument.startPage(pageInfo);

            android.graphics.Canvas canvas = page.getCanvas();
            android.graphics.Paint paint = new android.graphics.Paint();
            paint.setColor(android.graphics.Color.BLACK);

            // 2. Заголовок
            paint.setTextSize(20);
            paint.setFakeBoldText(true);
            canvas.drawText("График платежей по кредиту", 40, 50, paint);

            // 3. Таблица (кратко: месяц, платёж, остаток)
            paint.setTextSize(11);
            paint.setFakeBoldText(false);
            int y = 90;
            canvas.drawText("Мес. | Платёж | Остаток", 40, y, paint);
            y += 18;
            canvas.drawLine(40, y - 10, 555, y - 10, paint);

            for (int i = 0; i < schedule.getPayments().size(); i++) {
                if (y > 380) break; // оставляем место для графика
                Payment p = schedule.getPayments().get(i);
                String line = p.getMonth() + " | " + p.getTotalPayment() + " | " + p.getRemainingDebt();
                canvas.drawText(line, 40, y, paint);
                y += 18;
            }

            // 4. Векторный график через LineChart
            LineChart pdfChart = new LineChart(requireContext());
            List<Entry> entries = new ArrayList<>();
            for (int i = 0; i < schedule.getPayments().size(); i++) {
                float remaining = schedule.getPayments().get(i).getRemainingDebt().floatValue();
                entries.add(new Entry(i, remaining));
            }

            LineDataSet dataSet = new LineDataSet(entries, "Остаток долга");
            dataSet.setColor(0xFF2E7D32);
            dataSet.setLineWidth(2f);
            dataSet.setCircleRadius(3f);
            dataSet.setCircleColor(0xFF2E7D32);
            dataSet.setDrawFilled(true);
            dataSet.setFillColor(0xFF2E7D32);
            dataSet.setFillAlpha(50);

            LineData lineData = new LineData(dataSet);
            pdfChart.setData(lineData);
            pdfChart.getAxisRight().setEnabled(false);
            pdfChart.getDescription().setEnabled(false);

            // 5. Измеряем, раскладываем и рисуем график на Canvas PDF
            int chartWidth = 515;  // ширина страницы минус отступы
            int chartHeight = 300;
            pdfChart.measure(
                    android.view.View.MeasureSpec.makeMeasureSpec(chartWidth, android.view.View.MeasureSpec.EXACTLY),
                    android.view.View.MeasureSpec.makeMeasureSpec(chartHeight, android.view.View.MeasureSpec.EXACTLY)
            );
            pdfChart.layout(0, 0, pdfChart.getMeasuredWidth(), pdfChart.getMeasuredHeight());

            canvas.save();
            canvas.translate(40, 420); // позиция графика на странице
            pdfChart.draw(canvas);
            canvas.restore();

            pdfDocument.finishPage(page);

            // 6. Сохраняем в файл
            java.io.File cacheDir = new java.io.File(requireContext().getCacheDir(), "exports");
            if (!cacheDir.exists()) cacheDir.mkdirs();
            java.io.File file = new java.io.File(cacheDir, "credit_schedule.pdf");

            java.io.FileOutputStream fos = new java.io.FileOutputStream(file);
            pdfDocument.writeTo(fos);
            fos.close();
            pdfDocument.close();

            // 7. Открываем диалог «Поделиться»
            shareFile(file);

        } catch (Exception e) {
            android.widget.Toast.makeText(requireContext(), "Ошибка PDF: " + e.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private void shareFile(java.io.File file) {
        android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(
                requireContext(),
                requireContext().getPackageName() + ".fileprovider",
                file
        );

        android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_SEND);
        intent.setType("application/pdf");
        intent.putExtra(android.content.Intent.EXTRA_STREAM, uri);
        intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);

        startActivity(android.content.Intent.createChooser(intent, "Отправить PDF"));
    }
}