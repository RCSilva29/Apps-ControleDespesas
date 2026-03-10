package com.example.controledespesas_app.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "entry",
        indices = {@Index("monthSheetId")}
)
public class EntryEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    // referencia ao mês
    public long monthSheetId;

    // EXPENSE ou INCOME
    @NonNull
    public String type = "";

    // coluna A (descrição)
    public String name;

    // valor em centavos
    public long valueCents;

    // observação opcional
    public String notes;

    // pago (destacar amarelo)
    public boolean paid;

    // ordem na lista
    public int sortOrder;
}