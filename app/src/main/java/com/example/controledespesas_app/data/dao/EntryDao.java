package com.example.controledespesas_app.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.controledespesas_app.data.entity.EntryEntity;

import java.util.List;

@Dao
public interface EntryDao {

    @Query("SELECT * FROM entry WHERE id = :id LIMIT 1")
    EntryEntity getById(long id);

    @Query("SELECT * FROM entry WHERE monthSheetId = :monthId ORDER BY sortOrder")
    List<EntryEntity> getEntries(long monthId);

    @Query("SELECT * FROM entry WHERE monthSheetId = :monthId AND type = 'EXPENSE' ORDER BY sortOrder")
    List<EntryEntity> getExpenses(long monthId);

    @Query("SELECT * FROM entry WHERE monthSheetId = :monthId AND type = 'INCOME' ORDER BY sortOrder")
    List<EntryEntity> getIncomes(long monthId);

    @Query("SELECT COUNT(*) FROM entry WHERE monthSheetId = :monthId")
    int countEntries(long monthId);

    @Insert
    void insert(EntryEntity entry);

    @Update
    void update(EntryEntity entry);

    @Query("DELETE FROM entry WHERE id = :id")
    void delete(long id);

    @Query("SELECT COALESCE(SUM(valueCents),0) FROM entry WHERE monthSheetId = :monthId AND type = 'EXPENSE'")
    long totalExpenses(long monthId);

    @Query("SELECT COALESCE(SUM(valueCents),0) FROM entry WHERE monthSheetId = :monthId AND type = 'INCOME'")
    long totalIncome(long monthId);
}