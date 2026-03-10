package com.example.controledespesas_app.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.controledespesas_app.data.dao.EntryDao;
import com.example.controledespesas_app.data.dao.MonthDao;
import com.example.controledespesas_app.data.entity.EntryEntity;
import com.example.controledespesas_app.data.entity.MonthEntity;

@Database(
        entities = {MonthEntity.class, EntryEntity.class},
        version = 2, // aumentamos a versão
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract MonthDao monthDao();
    public abstract EntryDao entryDao();

    public static synchronized AppDatabase getInstance(Context context) {

        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "despesas_db"
                    )
                    // recria o banco automaticamente se o schema mudar
                    .fallbackToDestructiveMigration()
                    .build();
        }

        return instance;
    }
}