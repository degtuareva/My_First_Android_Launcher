package com.example.myapplication.data.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "reminders")
public class ReminderEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String title;      // Например, "Платёж по кредиту"
    private String message;    // Детали
    private long triggerTime;  // Время (timestamp) в миллисекундах

    public ReminderEntity(String title, String message, long triggerTime) {
        this.title = title;
        this.message = message;
        this.triggerTime = triggerTime;
    }

    // Геттеры (сеттеры не нужны, если мы только создаем)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public long getTriggerTime() { return triggerTime; }
}