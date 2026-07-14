package com.example.beam.ui.dashboard;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.beam.R;
import com.example.beam.data.Transaction;
import com.example.beam.ui.TransactionViewModel;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    private TransactionViewModel viewModel;
    private TransactionAdapter adapter;
    private TextView tvBalance, tvIncome, tvExpense;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvBalance = view.findViewById(R.id.tvTotalBalance);
        tvIncome = view.findViewById(R.id.tvIncomeValue);
        tvExpense = view.findViewById(R.id.tvExpenseValue);

        RecyclerView recyclerView = view.findViewById(R.id.rvTransactions);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new TransactionAdapter();
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(requireActivity()).get(TransactionViewModel.class);

        adapter.setOnTransactionLongClickListener(this::showDeleteDialog);

        viewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            adapter.setTransactions(transactions);
        });

        viewModel.getTotalIncome().observe(getViewLifecycleOwner(), income -> {
            double value = income != null ? income : 0.0;
            tvIncome.setText(String.format(Locale.getDefault(), "₱%.2f", value));
        });

        viewModel.getTotalExpense().observe(getViewLifecycleOwner(), expense -> {
            double value = expense != null ? expense : 0.0;
            tvExpense.setText(String.format(Locale.getDefault(), "₱%.2f", value));
        });

        viewModel.getTotalBalance().observe(getViewLifecycleOwner(), balance -> {
            double value = balance != null ? balance : 0.0;
            tvBalance.setText(String.format(Locale.getDefault(), "₱%.2f", value));
        });
    }

    private void showDeleteDialog(Transaction transaction) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Transaction")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    viewModel.delete(transaction);
                    Toast.makeText(getContext(), "Transaction deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}