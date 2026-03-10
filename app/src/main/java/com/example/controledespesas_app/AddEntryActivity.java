package com.example.controledespesas_app;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.controledespesas_app.data.AppDatabase;
import com.example.controledespesas_app.data.entity.EntryEntity;
import com.example.controledespesas_app.data.entity.MonthEntity;

import java.util.Calendar;
import java.util.concurrent.Executors;

public class AddEntryActivity extends AppCompatActivity {

    public static final String EXTRA_ENTRY_ID = "entryId";

    private TextView txtTitle;
    private EditText edtName;
    private EditText edtValue;
    private EditText edtNotes;
    private RadioButton rbExpense;
    private RadioButton rbIncome;

    private long editingEntryId = -1;
    private int targetYear;
    private int targetMonth;

    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_entry);

        txtTitle = findViewById(R.id.txtTitle);
        edtName = findViewById(R.id.edtName);
        edtValue = findViewById(R.id.edtValue);
        edtNotes = findViewById(R.id.edtNotes);
        rbExpense = findViewById(R.id.rbExpense);
        rbIncome = findViewById(R.id.rbIncome);

        db = AppDatabase.getInstance(this);

        Button btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> save());

        Button btnCancel = findViewById(R.id.btnCancel);
        btnCancel.setOnClickListener(v -> finish());

        editingEntryId = getIntent().getLongExtra(EXTRA_ENTRY_ID, -1);

        // mês/ano recebidos da MainActivity
        Calendar cal = Calendar.getInstance();
        targetYear = getIntent().getIntExtra("year", cal.get(Calendar.YEAR));
        targetMonth = getIntent().getIntExtra("month", cal.get(Calendar.MONTH) + 1);

        if (editingEntryId > 0) {
            txtTitle.setText("Editar lançamento");
            btnSave.setText("Salvar alterações");
            loadEntry(editingEntryId);
        } else {
            txtTitle.setText("Adicionar lançamento");
            btnSave.setText("Salvar");
            rbExpense.setChecked(true);
        }
    }

    private void loadEntry(long id) {
        Executors.newSingleThreadExecutor().execute(() -> {
            EntryEntity e = db.entryDao().getById(id);
            if (e == null) return;

            runOnUiThread(() -> {
                edtName.setText(e.name == null ? "" : e.name);

                double reais = e.valueCents / 100.0;
                edtValue.setText(String.valueOf(reais).replace(".", ","));

                edtNotes.setText(e.notes == null ? "" : e.notes);

                if ("INCOME".equalsIgnoreCase(e.type)) {
                    rbIncome.setChecked(true);
                } else {
                    rbExpense.setChecked(true);
                }
            });
        });
    }

    private void save() {
        String name = edtName.getText().toString().trim();
        String valueStr = edtValue.getText().toString().trim();
        String notes = edtNotes.getText().toString().trim();
        String type = rbIncome.isChecked() ? "INCOME" : "EXPENSE";

        if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, "Informe o nome", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(valueStr)) {
            Toast.makeText(this, "Informe o valor", Toast.LENGTH_SHORT).show();
            return;
        }

        long valueCents;
        try {
            valueStr = valueStr.replace(",", ".");
            double value = Double.parseDouble(valueStr);
            valueCents = Math.round(value * 100.0);
        } catch (Exception ex) {
            Toast.makeText(this, "Valor inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {

            MonthEntity sheet = db.monthDao().findByYearMonth(targetYear, targetMonth);
            if (sheet == null) {
                sheet = new MonthEntity();
                sheet.year = targetYear;
                sheet.month = targetMonth;
                sheet.notes = "Controle mensal";
                sheet.id = db.monthDao().insert(sheet);
            }

            if (editingEntryId > 0) {
                EntryEntity existing = db.entryDao().getById(editingEntryId);
                if (existing == null) return;

                existing.type = type;
                existing.name = name;
                existing.valueCents = valueCents;
                existing.notes = notes;

                db.entryDao().update(existing);

                runOnUiThread(() -> {
                    Toast.makeText(this, "Alterado!", Toast.LENGTH_SHORT).show();
                    finish();
                });

            } else {
                int nextOrder = db.entryDao().countEntries(sheet.id) + 1;

                EntryEntity e = new EntryEntity();
                e.monthSheetId = sheet.id;
                e.type = type;
                e.name = name;
                e.valueCents = valueCents;
                e.notes = notes;
                e.paid = false;
                e.sortOrder = nextOrder;

                db.entryDao().insert(e);

                runOnUiThread(() -> {
                    Toast.makeText(this, "Salvo!", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }
}