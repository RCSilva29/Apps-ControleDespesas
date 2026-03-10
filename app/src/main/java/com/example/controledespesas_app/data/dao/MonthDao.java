package com.example.controledespesas_app.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.controledespesas_app.data.entity.MonthEntity;

@Dao
public interface MonthDao {

    @Query("SELECT * FROM month WHERE year = :year AND month = :month LIMIT 1")
    MonthEntity findByYearMonth(int year, int month);

    @Insert
    long insert(MonthEntity month);
}