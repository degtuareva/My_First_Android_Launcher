package com.example.myapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.data.network.ApiService;
import com.example.myapplication.data.network.RetrofitClient;
import com.example.myapplication.database.AppDatabase;
import com.example.myapplication.database.CalculationEntity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistoryActivity extends AppCompatActivity {

    // Объявляем переменные
    private RecyclerView recyclerView;       // Список для отображения истории
    private HistoryAdapter adapter;          // Адаптер (связывает данные с видом)
    private AppDatabase db;                  // Наша база данных Room

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Находим Toolbar
        com.google.android.material.appbar.MaterialToolbar toolbar = findViewById(R.id.toolbar);
        Button btnExport = findViewById(R.id.btnExportCsv);
        btnExport.setOnClickListener(v -> exportToCsv());

        // Вешаем обработчик на стрелочку "Назад"
        toolbar.setNavigationOnClickListener(v -> {
            // 1. Создаем намерение вернуться на главный экран
            android.content.Intent intent = new android.content.Intent(HistoryActivity.this, MainActivity.class);

            // 2. Очищаем стек Activity (чтобы не было дублей)
            // FLAG_ACTIVITY_CLEAR_TOP: если MainActivity уже есть в стеке, она откроется, а всё что над ней — закроется
            // FLAG_ACTIVITY_SINGLE_TOP: не создавать новый экземпляр, если он уже есть
            intent.setFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);

            // 3. Запускаем MainActivity
            startActivity(intent);

            // 4. Закрываем текущую HistoryActivity
            finish();
        });

        // 1. Находим RecyclerView на экране
        recyclerView = findViewById(R.id.recyclerViewHistory);

        // 2. Настраиваем менеджер компоновки (список будет вертикальным)
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 3. Получаем экземпляр базы данных
        db = AppDatabase.getInstance(this);

        // 4. Инициализируем адаптер.
        // Передаем ему пустой список и слушатель для кнопки "Удалить"
        adapter = new HistoryAdapter(new ArrayList<>(), new HistoryAdapter.OnDeleteClickListener() {
            @Override
            public void onDeleteClick(CalculationEntity item) {
                // Этот код выполнится при нажатии на корзину
                // Удаляем запись из базы данных
                db.calculationDao().delete(item);
                // После удаления перезагружаем список, чтобы он обновился
                loadHistory();
            }
        });

        // 5. Устанавливаем адаптер в RecyclerView
        recyclerView.setAdapter(adapter);

        // 6. Загружаем данные из базы
        loadHistory();
    }

    private void exportToCsv() {
        // 1. Получаем данные из базы
        List<CalculationEntity> history = db.calculationDao().getAllCalculations();

        if (history.isEmpty()) {
            Toast.makeText(this, "История пуста", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Формируем CSV-строку
        StringBuilder csv = new StringBuilder();
        csv.append("ID;Сумма;Срок;Ставка;Тип;Дата\n"); // Заголовки

        for (CalculationEntity item : history) {
            csv.append(item.getId()).append(";")
                    .append(item.getAmount()).append(";")
                    .append(item.getTermMonths()).append(";")
                    .append(item.getAnnualRate()).append(";")
                    .append(item.getPaymentType()).append(";")
                    .append(new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale.getDefault())
                            .format(new java.util.Date(item.getCreatedAt())))
                    .append("\n");
        }

        // 3. Сохраняем в файл
        try {
            // Создаем файл в кэше приложения
            java.io.File cacheDir = new java.io.File(getCacheDir(), "exports");
            if (!cacheDir.exists()) cacheDir.mkdirs();

            java.io.File file = new java.io.File(cacheDir, "credit_history.csv");
            java.io.FileWriter writer = new java.io.FileWriter(file);
            writer.write(csv.toString());
            writer.close();

            // 4. Открываем диалог "Поделиться"
            shareFile(file);

        } catch (Exception e) {
            Toast.makeText(this, "Ошибка сохранения: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void shareFile(java.io.File file) {
        // Получаем URI через FileProvider
        android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                file
        );

        // Создаем Intent для отправки файла
        android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_SEND);
        intent.setType("text/csv");
        intent.putExtra(android.content.Intent.EXTRA_STREAM, uri);
        intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);

        // Показываем системный диалог выбора приложения (Telegram, Excel, Почта)
        startActivity(android.content.Intent.createChooser(intent, "Отправить CSV"));
    }

    /**
     * Загружает все записи из базы данных и обновляет список.
     */
    private void loadHistory() {
        // 1. Показываем локальные данные (мгновенно)
        List<CalculationEntity> localHistory = db.calculationDao().getAllCalculations();
        adapter.updateData(localHistory);

        // 2. Пытаемся загрузить с сервера в фоне
        ApiService api = RetrofitClient.getApiService();
        // Временно передаем пустой токен (потом заменим на реальный)
        api.loadHistory("Bearer ").enqueue(new Callback<List<CalculationEntity>>() {
            @Override
            public void onResponse(Call<List<CalculationEntity>> call, Response<List<CalculationEntity>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Сервер вернул данные!
                    List<CalculationEntity> serverHistory = response.body();

                    // Очищаем локальную базу и сохраняем серверные данные
                    db.calculationDao().deleteAll();
                    for (CalculationEntity item : serverHistory) {
                        db.calculationDao().insert(item);
                    }

                    // Обновляем список на экране
                    adapter.updateData(serverHistory);
                }
            }

            @Override
            public void onFailure(Call<List<CalculationEntity>> call, Throwable t) {
                // Ошибка сети — ничего не делаем, остаемся на локальных данных
                // Можно показать Toast, но лучше не мешать пользователю
            }
        });
    }
}