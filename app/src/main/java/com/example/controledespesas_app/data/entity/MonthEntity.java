package com.example.controledespesas_app.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "month")
public class MonthEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public int year;

    public int month;

    public String notes;
}