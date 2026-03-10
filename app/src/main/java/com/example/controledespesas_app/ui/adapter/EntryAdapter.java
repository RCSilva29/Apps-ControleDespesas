package com.example.controledespesas_app.ui.adapter;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.controledespesas_app.R;
import com.example.controledespesas_app.data.entity.EntryEntity;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EntryAdapter extends RecyclerView.Adapter<EntryAdapter.ViewHolder> {

    public interface EntryActions {
        void onTogglePaid(EntryEntity entry);
        void onEdit(EntryEntity entry);
        void onDelete(EntryEntity entry);
    }

    private final List<EntryEntity> entries = new ArrayList<>();
    private final EntryActions actions;

    private final NumberFormat currency =
            NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public EntryAdapter(@NonNull List<EntryEntity> initial, @NonNull EntryActions actions) {
        this.entries.addAll(initial);
        this.actions = actions;
    }

    public void setItems(List<EntryEntity> newItems) {
        entries.clear();
        if (newItems != null) {
            entries.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView txtName;
        final TextView txtValue;

        ViewHolder(@NonNull View view) {
            super(view);
            txtName = view.findViewById(R.id.txtName);
            txtValue = view.findViewById(R.id.txtValue);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_entry, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EntryEntity e = entries.get(position);

        // Nome + observação
        String label = (e.name == null ? "" : e.name);
        if (e.notes != null && !e.notes.trim().isEmpty()) {
            label += "\n" + e.notes.trim();
        }
        holder.txtName.setText(label);

        holder.txtValue.setText(currency.format(e.valueCents / 100.0));

        // ✅ REGRA DE COR
        // 1) valor zero = azul (não paga / não clicável para "pago")
        // 2) pago = amarelo
        // 3) restante = padrão
        if (e.valueCents == 0) {
            holder.itemView.setBackgroundResource(R.drawable.cell_income_blue);
        } else if (e.paid) {
            holder.itemView.setBackgroundColor(0xFFFFFF99); // amarelo
        } else {
            holder.itemView.setBackgroundResource(R.drawable.cell_border);
        }

        // Clique
        holder.itemView.setOnClickListener(v -> {
            // ✅ DESPESA COM VALOR ZERO NÃO VIRA PAGA
            if (e.valueCents == 0) {
                return;
            }

            if (e.paid) {
                new AlertDialog.Builder(v.getContext())
                        .setTitle("Desmarcar pagamento?")
                        .setMessage("Este lançamento está marcado como pago.\nDeseja realmente desmarcar?")
                        .setPositiveButton("Desmarcar", (d, w) -> actions.onTogglePaid(e))
                        .setNegativeButton("Cancelar", null)
                        .show();
            } else {
                actions.onTogglePaid(e);
            }
        });

        // Long press = menu Edit/Delete
        holder.itemView.setOnLongClickListener(v -> {
            String[] items = new String[]{"Editar", "Excluir"};
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Opções")
                    .setItems(items, (d, which) -> {
                        if (which == 0) {
                            actions.onEdit(e);
                        } else {
                            actions.onDelete(e);
                        }
                    })
                    .show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }
}