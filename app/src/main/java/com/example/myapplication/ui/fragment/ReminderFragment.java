package com.example.myapplication.ui.fragment;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.R;
import com.example.myapplication.ReminderReceiver;
import com.example.myapplication.data.database.AppDatabase;
import com.example.myapplication.data.database.ReminderEntity;

import java.util.Calendar;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ReminderFragment extends Fragment {

    private EditText etTitle, etMessage;
    private long selectedTime = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reminder, container, false);

        etTitle = view.findViewById(R.id.etTitle);
        etMessage = view.findViewById(R.id.etMessage);
        Button btnPickDate = view.findViewById(R.id.btnPickDate);
        Button btnSave = view.findViewById(R.id.btnSaveReminder);
        // Проверяем, есть ли напоминания
        List<ReminderEntity> reminders = AppDatabase.getInstance(requireContext()).reminderDao().getAllReminders();
        if (reminders.isEmpty()) {
            view.findViewById(R.id.emptyStateReminder).setVisibility(View.VISIBLE);
        }


        btnPickDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.SECOND, 10);
            selectedTime = calendar.getTimeInMillis();
            Toast.makeText(requireContext(), "Время установлено: через 10 секунд", Toast.LENGTH_SHORT).show();
        });

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString();
            String message = etMessage.getText().toString();

            if (title.isEmpty() || selectedTime == 0) {
                com.google.android.material.snackbar.Snackbar.make(
                        view,
                        "Заполните название и выберите время",
                        com.google.android.material.snackbar.Snackbar.LENGTH_LONG
                ).show();
                return;
            }

            ReminderEntity reminder = new ReminderEntity(title, message, selectedTime);
            AppDatabase.getInstance(requireContext()).reminderDao().insert(reminder);

            scheduleAlarm(reminder);

            Toast.makeText(requireContext(), "Напоминание сохранено!", Toast.LENGTH_SHORT).show();
        });

        return view;
    }

    private void scheduleAlarm(ReminderEntity reminder) {
        AlarmManager alarmManager = (AlarmManager) requireActivity().getSystemService(Context.ALARM_SERVICE);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Intent intent = new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(intent);
                Toast.makeText(requireContext(), "Разрешите точные будильники", Toast.LENGTH_LONG).show();
                return;
            }
        }

        Intent intent = new Intent(requireContext(), ReminderReceiver.class);
        intent.putExtra("title", reminder.getTitle());
        intent.putExtra("message", reminder.getMessage());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                requireContext(),
                reminder.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null) {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminder.getTriggerTime(), pendingIntent);
        }
    }
}