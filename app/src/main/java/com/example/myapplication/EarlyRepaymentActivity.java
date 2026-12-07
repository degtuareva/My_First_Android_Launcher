package com.example.myapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.data.model.EarlyRepaymentRequest;
import com.example.myapplication.data.model.EarlyRepaymentResponse;
import com.example.myapplication.data.network.ApiService;
import com.example.myapplication.data.network.RetrofitClient;

import java.math.BigDecimal;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EarlyRepaymentActivity extends AppCompatActivity {

    //Обьявляем переменные для полей
    private EditText etDebt,etPayment,etMonth;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_early_repayment);

        // ===== НАЧАЛО ВСТАВКИ: Кнопка "Назад" =====
        // Находим Toolbar
        com.google.android.material.appbar.MaterialToolbar toolbar = findViewById(R.id.toolbar);

        // Вешаем обработчик на стрелочку "Назад"
        toolbar.setNavigationOnClickListener(v -> {
            // Возвращаемся на главный экран
            android.content.Intent intent = new android.content.Intent(EarlyRepaymentActivity.this, MainActivity.class);
            intent.setFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
        // ===== КОНЕЦ ВСТАВКИ =====
        //Находим элементы на экране
        etDebt=findViewById(R.id.etEarlyRemainingDebt);
        etPayment=findViewById(R.id.etEarlyPayment);
        etMonth=findViewById(R.id.etEarlyMonth);
        tvResult=findViewById(R.id.tvEarlyResult);
        Button btnCalculate=findViewById(R.id.btnCalculateEarly);

        //Вешаем обработчик на кнопку
        btnCalculate.setOnClickListener(v -> {
            //Получаем данные из полей
            String debtStr=etDebt.getText().toString();
            String paymentStr=etPayment.getText().toString();
            String monthStr=etMonth.getText().toString();


            // Проверяем, что поля не пустые
            if (debtStr.isEmpty() || paymentStr.isEmpty() || monthStr.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }

            // Показываем, что идет загрузка
            tvResult.setText("Загрузка...");

            try {
                // Создаем объект запроса (используем фиксированные значения для срока и ставки,
                // так как на этом экране мы их не вводим. В реальном приложении их надо передавать из MainActivity)
                EarlyRepaymentRequest request = new EarlyRepaymentRequest(
                        new BigDecimal(debtStr),
                        36, // Срок (для теста)
                        BigDecimal.valueOf(18.5), // Ставка (для теста)
                        "ANNUITY", // Тип текущего платежа
                        new BigDecimal(paymentStr),
                        Integer.parseInt(monthStr),
                        "REDUCE_TERM" // Стратегия: уменьшить срок
                );

                // Отправляем запрос на сервер
                ApiService api = RetrofitClient.getApiService();
                api.calculateEarlyRepayment("Bearer ", request).enqueue(new Callback<EarlyRepaymentResponse>() {
                    @Override
                    public void onResponse(Call<EarlyRepaymentResponse> call, Response<EarlyRepaymentResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            EarlyRepaymentResponse res = response.body();
                            // Выводим результат на экран
                            String result = "Экономия: " + res.getInterestSaved() + " ₽\n" +
                                    "Сэкономлено месяцев: " + res.getMonthsSaved();
                            tvResult.setText(result);
                        } else {
                            // Сервер вернул ошибку (например, 400 или 401)
                            tvResult.setText("Ошибка сервера: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<EarlyRepaymentResponse> call, Throwable t) {
                        // Ошибка сети (сервер не запущен или неверный IP)
                        tvResult.setText("Ошибка сети: " + t.getMessage());
                    }
                });

            } catch (Exception e) {
                tvResult.setText("Ошибка ввода: проверьте числа");
            }

        });

    }
}