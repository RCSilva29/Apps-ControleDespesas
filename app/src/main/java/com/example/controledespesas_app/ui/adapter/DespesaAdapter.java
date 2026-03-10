package com.example.controledespesas_app.ui.adapter;

import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.controledespesas_app.R;
import com.example.controledespesas_app.data.entity.EntryEntity;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class DespesaAdapter extends RecyclerView.Adapter<DespesaAdapter.ViewHolder> {

    public interface DespesaActions {
        void onTogglePaid(EntryEntity entry);
        void onEdit(EntryEntity entry);
        void onDelete(EntryEntity entry);
        void onOrderChanged(List<EntryEntity> items);
        void onStartDrag(RecyclerView.ViewHolder viewHolder);
    }

    private final List<EntryEntity> items = new ArrayList<>();
    private final DespesaActions actions;

    private final NumberFormat currency =
            NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public DespesaAdapter(@NonNull DespesaActions actions) {
        this.actions = actions;
    }

    public void setItems(List<EntryEntity> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    public List<EntryEntity> getItems() {
        return items;
    }

    public void moveItem(int fromPosition, int toPosition) {
        if (fromPosition < 0 || toPosition < 0 ||
                fromPosition >= items.size() || toPosition >= items.size()) {
            return;
        }

        if (fromPosition == toPosition) {
            return;
        }

        EntryEntity movedItem = items.remove(fromPosition);
        items.add(toPosition, movedItem);
        notifyItemMoved(fromPosition, toPosition);

        for (int i = 0; i < items.size(); i++) {
            items.get(i).sortOrder = i + 1;
        }

        actions.onOrderChanged(new ArrayList<>(items));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName;
        TextView txtNotes;
        TextView txtValue;
        TextView dragHandle;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            txtNotes = itemView.findViewById(R.id.txtNotes);
            txtValue = itemView.findViewById(R.id.txtValue);
            dragHandle = itemView.findViewById(R.id.dragHandle);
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
        EntryEntity e = items.get(position);

        holder.txtName.setText(e.name == null ? "" : e.name);

        if (e.notes != null && !e.notes.trim().isEmpty()) {
            holder.txtNotes.setVisibility(View.VISIBLE);
            holder.txtNotes.setText(e.notes.trim());
        } else {
            holder.txtNotes.setVisibility(View.GONE);
            holder.txtNotes.setText("");
        }

        holder.txtValue.setText(currency.format(e.valueCents / 100.0));

        if (e.valueCents == 0) {
            holder.itemView.setBackgroundResource(R.drawable.cell_income_blue);
        } else if (e.paid) {
            holder.itemView.setBackgroundColor(0xFFFFFF99);
        } else {
            holder.itemView.setBackgroundResource(R.drawable.cell_border);
        }

        holder.itemView.setOnClickListener(v -> {
            if (e.valueCents == 0) return;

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

        holder.itemView.setOnLongClickListener(v -> {
            String[] opcoes = {"Editar", "Excluir"};
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Opções")
                    .setItems(opcoes, (d, which) -> {
                        if (which == 0) {
                            actions.onEdit(e);
                        } else {
                            actions.onDelete(e);
                        }
                    })
                    .show();
            return true;
        });

        holder.dragHandle.setOnTouchListener((v, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                actions.onStartDrag(holder);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}