package com.example.myapplication.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.ui.adapter.HistoryAdapter;
import com.example.myapplication.ui.viewmodel.HistoryViewModel;
import com.example.myapplication.R;
import com.example.myapplication.data.database.CalculationEntity;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;
@AndroidEntryPoint
public class HistoryFragment extends Fragment {

    private RecyclerView recyclerView;
    private HistoryAdapter adapter;
    private HistoryViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);
        //Инициализация ViewModel
        viewModel = new ViewModelProvider(this).get(HistoryViewModel.class);
        // Кнопка экспорта в PDF
        Button btnExportPdf = view.findViewById(R.id.btnExportPdf);
        btnExportPdf.setOnClickListener(v -> exportToPdf());
        recyclerView = view.findViewById(R.id.recyclerViewHistory);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new HistoryAdapter(new ArrayList<>(), item -> viewModel.deleteCalculation(item));
        recyclerView.setAdapter(adapter);


        viewModel.getHistoryList().observe(getViewLifecycleOwner(), history -> {
            if (history != null) adapter.updateData(history);
        });

        viewModel.getIsEmpty().observe(getViewLifecycleOwner(), isEmpty -> {
            View emptyView = view.findViewById(R.id.emptyStateLayout);
            if (isEmpty) {
                emptyView.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                emptyView.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            }
        });


        // Биометрическая защита и загрузка данных(когда ViewModel уже готов)
        androidx.biometric.BiometricManager biometricManager = androidx.biometric.BiometricManager.from(requireContext());
        int canAuthenticate = biometricManager.canAuthenticate(androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG);

        if (canAuthenticate == androidx.biometric.BiometricManager.BIOMETRIC_SUCCESS) {
            // Биометрия доступна — запрашиваем
            androidx.biometric.BiometricPrompt biometricPrompt = new androidx.biometric.BiometricPrompt(
                    this,
                    ContextCompat.getMainExecutor(requireContext()),
                    new androidx.biometric.BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(@NonNull androidx.biometric.BiometricPrompt.AuthenticationResult result) {
                            super.onAuthenticationSucceeded(result);
                            // Пользователь прошёл аутентификацию — загружаем данные
                            viewModel.loadHistory();
                        }
                    }
            );

            androidx.biometric.BiometricPrompt.PromptInfo promptInfo = new androidx.biometric.BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Доступ к истории")
                    .setSubtitle("Подтвердите личность")
                    .setNegativeButtonText("Отмена")
                    .build();

            biometricPrompt.authenticate(promptInfo);
        } else {
            // Биометрия недоступна — просто загружаем
            viewModel.loadHistory();
        }

        viewModel.loadHistory();

        return view;
    }

    private void exportToPdf() {
        List<CalculationEntity> history = viewModel.getHistoryList().getValue();
        if (history == null || history.isEmpty()) {
            Toast.makeText(requireContext(), "История пуста", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // 1. Создаём PDF-документ
            android.graphics.pdf.PdfDocument pdfDocument = new android.graphics.pdf.PdfDocument();
            android.graphics.pdf.PdfDocument.PageInfo pageInfo =
                    new android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4
            android.graphics.pdf.PdfDocument.Page page = pdfDocument.startPage(pageInfo);

            android.graphics.Canvas canvas = page.getCanvas();
            android.graphics.Paint paint = new android.graphics.Paint();
            paint.setColor(android.graphics.Color.BLACK);
            paint.setTextSize(16);

            // 2. Рисуем заголовок
            paint.setTextSize(24);
            paint.setFakeBoldText(true);
            canvas.drawText("История расчётов", 40, 50, paint);

            // 3. Рисуем таблицу
            paint.setTextSize(12);
            paint.setFakeBoldText(false);
            int y = 90;
            canvas.drawText("ID | Сумма | Срок | Ставка | Тип", 40, y, paint);
            y += 20;
            canvas.drawLine(40, y - 10, 555, y - 10, paint);

            for (CalculationEntity item : history) {
                if (y > 800) break; // если не влезает — обрываем (для простоты)
                String line = item.getId() + " | " + item.getAmount() + " | "
                        + item.getTermMonths() + " | " + item.getAnnualRate() + " | "
                        + item.getPaymentType();
                canvas.drawText(line, 40, y, paint);
                y += 20;
            }

            pdfDocument.finishPage(page);

            // 4. Сохраняем в файл
            java.io.File cacheDir = new java.io.File(requireContext().getCacheDir(), "exports");
            if (!cacheDir.exists()) cacheDir.mkdirs();
            java.io.File file = new java.io.File(cacheDir, "credit_history.pdf");

            java.io.FileOutputStream fos = new java.io.FileOutputStream(file);
            pdfDocument.writeTo(fos);
            fos.close();
            pdfDocument.close();

            // 5. Открываем диалог "Поделиться"
            shareFile(file);

        } catch (Exception e) {
            Toast.makeText(requireContext(), "Ошибка PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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