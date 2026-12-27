package com.example.myapplication.data.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ReminderDao {
    @Insert
    void insert(ReminderEntity reminder);

    @Query("SELECT * FROM reminders")
    List<ReminderEntity> getAllReminders();

    @Delete
    void delete(ReminderEntity reminder);
}