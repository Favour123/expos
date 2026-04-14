package com.finance.mobile.ui.main;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.finance.mobile.R;
import com.finance.mobile.model.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {
    public interface ActionListener {
        void onDelete(String transactionId);
    }

    private final List<Transaction> items = new ArrayList<>();
    private final ActionListener listener;

    public TransactionAdapter(ActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Transaction> transactions) {
        items.clear();
        items.addAll(transactions);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction tx = items.get(position);
        String sign = "income".equals(tx.getType()) ? "+" : "-";
        holder.title.setText(tx.getCategory());
        holder.meta.setText(tx.getDescription() + " • " + tx.getDateIso());
        holder.amount.setText(String.format(Locale.US, "%s$%.2f", sign, tx.getAmount()));
        holder.delete.setOnClickListener(v -> listener.onDelete(tx.getId()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView meta;
        TextView amount;
        TextView delete;

        TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txTitle);
            meta = itemView.findViewById(R.id.txMeta);
            amount = itemView.findViewById(R.id.txAmount);
            delete = itemView.findViewById(R.id.txDelete);
        }
    }
}
