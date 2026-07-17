package com.example.beam.ui.dashboard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.beam.R;
import com.example.beam.data.Transaction;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<Transaction> transactions = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private OnTransactionActionListener listener;

    public interface OnTransactionActionListener {
        void onDelete(Transaction transaction);
        void onEdit(Transaction transaction);
    }

    public void setOnTransactionActionListener(OnTransactionActionListener listener) {
        this.listener = listener;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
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
        Transaction transaction = transactions.get(position);
        holder.tvTitle.setText(transaction.getTitle());
        holder.tvDate.setText(dateFormat.format(new Date(transaction.getDate())));
        
        String prefix = "";
        int colorRes = R.color.text_dark;

        if ("INCOME".equals(transaction.getType())) {
            prefix = "+";
            colorRes = R.color.income_green;
        } else if ("EXPENSE".equals(transaction.getType())) {
            prefix = "-";
            colorRes = R.color.expense_red;
        } else if ("SAVINGS".equals(transaction.getType())) {
            prefix = "+";
            colorRes = R.color.pink_primary;
        } else if ("SPEND_SAVINGS".equals(transaction.getType())) {
            prefix = "-";
            colorRes = android.R.color.holo_orange_dark;
        }

        holder.tvAmount.setText(String.format(Locale.getDefault(), "%s₱%.2f", prefix, transaction.getAmount()));
        holder.tvAmount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), colorRes));

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(transaction);
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(transaction);
        });
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDate, tvAmount;
        ImageView btnDelete;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTransactionTitle);
            tvDate = itemView.findViewById(R.id.tvTransactionDate);
            tvAmount = itemView.findViewById(R.id.tvTransactionAmount);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}