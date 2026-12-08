package com.example.myapplication;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.database.AppDatabase;
import com.example.myapplication.database.ReminderEntity;

import java.util.Calendar;

public class ReminderActivity extends AppCompatActivity {

    private EditText etTitle, etMessage;
    private long selectedTime = 0; // Время в миллисекундах

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder);

        etTitle = findViewById(R.id.etTitle);
        etMessage = findViewById(R.id.etMessage);
        Button btnPickDate = findViewById(R.id.btnPickDate);
        Button btnSave = findViewById(R.id.btnSaveReminder);

        // Кнопка "Выбрать время" (для простоты ставим через 10 секунд)
        btnPickDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.SECOND, 10); // Через 10 секунд
            selectedTime = calendar.getTimeInMillis();
            Toast.makeText(this, "Время установлено: через 10 секунд", Toast.LENGTH_SHORT).show();
        });

        // Кнопка "Сохранить"
        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString();
            String message = etMessage.getText().toString();

            if (title.isEmpty() || selectedTime == 0) {
                Toast.makeText(this, "Заполните название и выберите время", Toast.LENGTH_SHORT).show();
                return;
            }

            // 1. Сохраняем в базу данных
            ReminderEntity reminder = new ReminderEntity(title, message, selectedTime);
            AppDatabase.getInstance(this).reminderDao().insert(reminder);

            // 2. Устанавливаем будильник
            scheduleAlarm(reminder);

            Toast.makeText(this, "Напоминание сохранено!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void scheduleAlarm(ReminderEntity reminder) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);

        // Передаем данные в Receiver, чтобы он знал, что показывать
        intent.putExtra("title", reminder.getTitle());
        intent.putExtra("message", reminder.getMessage());

        // Создаем PendingIntent (уникальный для каждого напоминания)
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                reminder.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Устанавливаем точный будильник
        if (alarmManager != null) {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminder.getTriggerTime(), pendingIntent);
        }
    }
}