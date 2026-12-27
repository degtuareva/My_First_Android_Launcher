package com.example.myapplication.data.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// 1. Добавляем ReminderEntity в список сущностей
@Database(entities = {CalculationEntity.class, ReminderEntity.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    // 2. Объявляем методы для всех DAO
    public abstract CalculationDao calculationDao();
    public abstract ReminderDao reminderDao(); // <-- ВОТ ЭТОТ МЕТОД

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "credit_database"
                    )
                    .fallbackToDestructiveMigration() // <-- ВАЖНО: удалит старые данные при смене версии
                    .allowMainThreadQueries()
                    .build();
        }
        return instance;
    }
}