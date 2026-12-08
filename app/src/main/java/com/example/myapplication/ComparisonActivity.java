package com.example.myapplication;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.calculator.AnnuityPaymentCalculator;
import com.example.myapplication.calculator.CreditRequest;
import com.example.myapplication.calculator.CreditSchedule;
import com.example.myapplication.calculator.DifferentialPaymentCalculator;
import com.example.myapplication.calculator.PaymentCalculatorFactory;
import com.example.myapplication.calculator.PaymentType;

import java.math.BigDecimal;

public class ComparisonActivity extends AppCompatActivity {

    private EditText etAmount1, etTerm1, etRate1;
    private EditText etAmount2, etTerm2, etRate2;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comparison);

        // 1. Находим Toolbar и настраиваем "Назад"
        com.google.android.material.appbar.MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // 2. Находим все поля
        etAmount1 = findViewById(R.id.etAmount1);
        etTerm1 = findViewById(R.id.etTerm1);
        etRate1 = findViewById(R.id.etRate1);
        etAmount2 = findViewById(R.id.etAmount2);
        etTerm2 = findViewById(R.id.etTerm2);
        etRate2 = findViewById(R.id.etRate2);
        tvResult = findViewById(R.id.tvComparisonResult);
        Button btnCompare = findViewById(R.id.btnCompare);

        // Настраиваем Spinner для Варианта 1
        Spinner spinnerType1 = findViewById(R.id.spinnerType1);
        String[] types = {"Аннуитетный", "Дифференцированный"};
        ArrayAdapter<String> adapter1 = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, types);
        adapter1.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType1.setAdapter(adapter1);

        // Настраиваем Spinner для Варианта 2
        Spinner spinnerType2 = findViewById(R.id.spinnerType2);
        ArrayAdapter<String> adapter2 = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, types);
        adapter2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType2.setAdapter(adapter2);
        // 3. Обработчик кнопки
        btnCompare.setOnClickListener(v -> compareCredits());
    }

    private void compareCredits() {
        try {
            // Считываем данные для первого варианта
            BigDecimal amount1 = new BigDecimal(etAmount1.getText().toString());
            int term1 = Integer.parseInt(etTerm1.getText().toString());
            BigDecimal rate1 = new BigDecimal(etRate1.getText().toString());

            // Считываем данные для второго варианта
            BigDecimal amount2 = new BigDecimal(etAmount2.getText().toString());
            int term2 = Integer.parseInt(etTerm2.getText().toString());
            BigDecimal rate2 = new BigDecimal(etRate2.getText().toString());

            // Определяем тип для Варианта 1
            Spinner spinner1 = findViewById(R.id.spinnerType1);
            PaymentType type1 = spinner1.getSelectedItemPosition() == 0 ? PaymentType.ANNUITY : PaymentType.DIFFERENTIAL;

            // Определяем тип для Варианта 2
            Spinner spinner2 = findViewById(R.id.spinnerType2);
            PaymentType type2 = spinner2.getSelectedItemPosition() == 0 ? PaymentType.ANNUITY : PaymentType.DIFFERENTIAL;

            // Создаем запросы с учетом выбранного типа
            CreditRequest request1 = new CreditRequest(amount1, term1, rate1, type1);
            CreditRequest request2 = new CreditRequest(amount2, term2, rate2, type2);

            // Выбираем калькулятор через фабрику (у вас она уже есть)
            PaymentCalculatorFactory factory = new PaymentCalculatorFactory(
                    new AnnuityPaymentCalculator(),
                    new DifferentialPaymentCalculator()
            );

            CreditSchedule schedule1 = factory.getCalculator(type1).calculate(request1);
            CreditSchedule schedule2 = factory.getCalculator(type2).calculate(request2);

            // Сравниваем переплаты
            BigDecimal overpayment1 = schedule1.getTotalInterest();
            BigDecimal overpayment2 = schedule2.getTotalInterest();

            // Формируем результат
            String resultText;
            if (overpayment1.compareTo(overpayment2) < 0) {
                resultText = "Вариант 1 выгоднее!\n" +
                        "Переплата 1: " + overpayment1 + " ₽\n" +
                        "Переплата 2: " + overpayment2 + " ₽";
            } else if (overpayment1.compareTo(overpayment2) > 0) {
                resultText = "Вариант 2 выгоднее!\n" +
                        "Переплата 1: " + overpayment1 + " ₽\n" +
                        "Переплата 2: " + overpayment2 + " ₽";
            } else {
                resultText = "Оба варианта одинаковы по переплате.\n" +
                        "Переплата: " + overpayment1 + " ₽";
            }

            tvResult.setText(resultText);

        } catch (Exception e) {
            Toast.makeText(this, "Заполните все поля корректно", Toast.LENGTH_SHORT).show();
        }
    }
}