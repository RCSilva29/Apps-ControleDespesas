package com.example.controledespesas_app;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.controledespesas_app.data.AppDatabase;
import com.example.controledespesas_app.data.entity.EntryEntity;
import com.example.controledespesas_app.data.entity.MonthEntity;
import com.example.controledespesas_app.ui.adapter.DespesaAdapter;

import java.text.DateFormatSymbols;
import java.text.NumberFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private RecyclerView recyclerDespesas;
    private DespesaAdapter despesaAdapter;
    private LinearLayout containerRendas;

    private TextView txtMesReferencia;
    private TextView txtTotalDespesasValue;
    private TextView txtSobraValue;
    private TextView btnMesAnterior;
    private TextView btnMesProximo;

    private final NumberFormat currency =
            NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    private AppDatabase db;
    private ItemTouchHelper itemTouchHelper;

    private int viewingYear;
    private int viewingMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View rootMain = findViewById(R.id.rootMain);
        View topBar = findViewById(R.id.topBar);
        View btnAddView = findViewById(R.id.btnAdd);

        ViewCompat.setOnApplyWindowInsetsListener(rootMain, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            topBar.setPadding(
                    topBar.getPaddingLeft(),
                    dp(12) + systemBars.top,
                    topBar.getPaddingRight(),
                    dp(8)
            );

            LinearLayout.LayoutParams params =
                    (LinearLayout.LayoutParams) btnAddView.getLayoutParams();
            params.bottomMargin = dp(12) + systemBars.bottom;
            btnAddView.setLayoutParams(params);

            return insets;
        });

        recyclerDespesas = findViewById(R.id.recyclerDespesas);
        recyclerDespesas.setLayoutManager(new LinearLayoutManager(this));

        containerRendas = findViewById(R.id.containerRendas);

        txtMesReferencia = findViewById(R.id.txtMesReferencia);
        txtTotalDespesasValue = findViewById(R.id.txtTotalDespesasValue);
        txtSobraValue = findViewById(R.id.txtSobraValue);

        btnMesAnterior = findViewById(R.id.btnMesAnterior);
        btnMesProximo = findViewById(R.id.btnMesProximo);

        db = AppDatabase.getInstance(this);

        despesaAdapter = new DespesaAdapter(new DespesaAdapter.DespesaActions() {
            @Override
            public void onTogglePaid(EntryEntity entry) {
                executor.execute(() -> {
                    entry.paid = !entry.paid;
                    db.entryDao().update(entry);
                    carregarTelaDoMes();
                });
            }

            @Override
            public void onEdit(EntryEntity entry) {
                android.content.Intent it =
                        new android.content.Intent(MainActivity.this, AddEntryActivity.class);
                it.putExtra(AddEntryActivity.EXTRA_ENTRY_ID, entry.id);
                it.putExtra("year", viewingYear);
                it.putExtra("month", viewingMonth);
                startActivity(it);
            }

            @Override
            public void onDelete(EntryEntity entry) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Excluir lançamento?")
                        .setMessage("Deseja excluir este lançamento?\n\n" +
                                (entry.name == null ? "" : entry.name))
                        .setNegativeButton("Cancelar", null)
                        .setPositiveButton("Confirmar", (d, w) -> executor.execute(() -> {
                            db.entryDao().delete(entry.id);
                            carregarTelaDoMes();
                        }))
                        .show();
            }

            @Override
            public void onOrderChanged(List<EntryEntity> items) {
                executor.execute(() -> {
                    for (EntryEntity item : items) {
                        db.entryDao().update(item);
                    }
                });
            }

            @Override
            public void onStartDrag(RecyclerView.ViewHolder viewHolder) {
                if (itemTouchHelper != null) {
                    itemTouchHelper.startDrag(viewHolder);
                }
            }
        });

        recyclerDespesas.setAdapter(despesaAdapter);

        Calendar cal = Calendar.getInstance();
        viewingYear = cal.get(Calendar.YEAR);
        viewingMonth = cal.get(Calendar.MONTH) + 1;

        btnMesAnterior.setOnClickListener(v -> {
            if (viewingMonth == 1) {
                viewingMonth = 12;
                viewingYear--;
            } else {
                viewingMonth--;
            }
            carregarTelaDoMes();
        });

        btnMesProximo.setOnClickListener(v -> {
            if (viewingMonth == 12) {
                viewingMonth = 1;
                viewingYear++;
            } else {
                viewingMonth++;
            }
            carregarTelaDoMes();
        });

        Button btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(v -> {
            android.content.Intent it = new android.content.Intent(this, AddEntryActivity.class);
            it.putExtra("year", viewingYear);
            it.putExtra("month", viewingMonth);
            startActivity(it);
        });

        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(
                ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0) {

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                int from = viewHolder.getAdapterPosition();
                int to = target.getAdapterPosition();

                if (from == RecyclerView.NO_POSITION || to == RecyclerView.NO_POSITION) {
                    return false;
                }

                despesaAdapter.moveItem(from, to);
                return true;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                // sem swipe
            }

            @Override
            public boolean isLongPressDragEnabled() {
                return false;
            }
        };

        itemTouchHelper = new ItemTouchHelper(callback);
        itemTouchHelper.attachToRecyclerView(recyclerDespesas);

        carregarTelaDoMes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarTelaDoMes();
    }

    private void carregarTelaDoMes() {
        executor.execute(() -> {

            String nomeMes = new DateFormatSymbols(new Locale("pt", "BR"))
                    .getMonths()[viewingMonth - 1];
            String mesReferencia = nomeMes.toUpperCase(new Locale("pt", "BR")) + "/" + viewingYear;

            MonthEntity sheet = db.monthDao().findByYearMonth(viewingYear, viewingMonth);
            if (sheet == null) {
                sheet = new MonthEntity();
                sheet.year = viewingYear;
                sheet.month = viewingMonth;
                sheet.notes = "Controle mensal";

                sheet.id = db.monthDao().insert(sheet);

                copiarMesAnterior(sheet);
            }

            List<EntryEntity> expenses = db.entryDao().getExpenses(sheet.id);
            List<EntryEntity> incomes = db.entryDao().getIncomes(sheet.id);

            long totalExpenseCents = db.entryDao().totalExpenses(sheet.id);
            long totalIncomeCents = db.entryDao().totalIncome(sheet.id);
            long sobraCents = totalIncomeCents - totalExpenseCents;

            String totalDesp = currency.format(totalExpenseCents / 100.0);
            String sobraStr = currency.format(sobraCents / 100.0);

            runOnUiThread(() -> {
                txtMesReferencia.setText(mesReferencia);
                txtTotalDespesasValue.setText(totalDesp);

                despesaAdapter.setItems(expenses);
                renderRendasAsCells(incomes);

                txtSobraValue.setText(sobraStr);
                txtSobraValue.setTextColor(sobraCents < 0 ? 0xFFFF0000 : 0xFF000000);
            });
        });
    }

    private void renderRendasAsCells(List<EntryEntity> incomes) {
        containerRendas.removeAllViews();

        for (EntryEntity e : incomes) {
            if (e == null) continue;

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBackgroundResource(R.drawable.cell_income_blue);

            TextView left = new TextView(this);
            left.setLayoutParams(new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1
            ));
            left.setPadding(dp(10), dp(8), dp(10), dp(8));
            left.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);

            String leftText = (e.name == null ? "" : e.name);
            if (e.notes != null && !e.notes.trim().isEmpty()) {
                leftText += "\n" + e.notes.trim();
            }
            left.setText(leftText);

            View divider = new View(this);
            divider.setLayoutParams(new LinearLayout.LayoutParams(
                    dp(1),
                    LinearLayout.LayoutParams.MATCH_PARENT
            ));
            divider.setBackgroundResource(R.drawable.vertical_divider);

            TextView right = new TextView(this);
            right.setLayoutParams(new LinearLayout.LayoutParams(
                    dp(140),
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            right.setPadding(dp(10), dp(8), dp(10), dp(8));
            right.setGravity(android.view.Gravity.END);
            right.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
            right.setText(currency.format(e.valueCents / 100.0));

            row.addView(left);
            row.addView(divider);
            row.addView(right);

            row.setOnLongClickListener(v -> {
                String[] items = new String[]{"Editar", "Excluir"};
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Opções")
                        .setItems(items, (d, which) -> {
                            if (which == 0) {
                                android.content.Intent it =
                                        new android.content.Intent(MainActivity.this, AddEntryActivity.class);
                                it.putExtra(AddEntryActivity.EXTRA_ENTRY_ID, e.id);
                                it.putExtra("year", viewingYear);
                                it.putExtra("month", viewingMonth);
                                startActivity(it);
                            } else {
                                new AlertDialog.Builder(MainActivity.this)
                                        .setTitle("Excluir lançamento?")
                                        .setMessage("Deseja excluir este lançamento?\n\n" +
                                                (e.name == null ? "" : e.name))
                                        .setNegativeButton("Cancelar", null)
                                        .setPositiveButton("Confirmar", (d2, w2) -> executor.execute(() -> {
                                            db.entryDao().delete(e.id);
                                            carregarTelaDoMes();
                                        }))
                                        .show();
                            }
                        })
                        .show();
                return true;
            });

            containerRendas.addView(row);
        }
    }

    private void copiarMesAnterior(MonthEntity novoMes) {
        Calendar cal = Calendar.getInstance();
        cal.set(novoMes.year, novoMes.month - 2, 1);

        int prevYear = cal.get(Calendar.YEAR);
        int prevMonth = cal.get(Calendar.MONTH) + 1;

        MonthEntity anterior = db.monthDao().findByYearMonth(prevYear, prevMonth);
        if (anterior == null) return;

        List<EntryEntity> oldEntries = db.entryDao().getEntries(anterior.id);

        for (EntryEntity old : oldEntries) {
            EntryEntity e = new EntryEntity();

            e.monthSheetId = novoMes.id;
            e.name = old.name;
            e.notes = old.notes;
            e.valueCents = old.valueCents;
            e.type = old.type;
            e.sortOrder = old.sortOrder;
            e.paid = false;

            db.entryDao().insert(e);
        }
    }

    private int dp(int v) {
        float d = getResources().getDisplayMetrics().density;
        return Math.round(v * d);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}