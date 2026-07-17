package com.example.beam.ui.wallet;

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
import com.example.beam.ui.dashboard.TransactionAdapter;
import java.util.List;
import java.util.stream.Collectors;

public class SavingsRecordFragment extends Fragment {

    private TransactionViewModel viewModel;
    private TransactionAdapter adapter;
    private RecyclerView rvRecord;
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_savings_record, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvRecord = view.findViewById(R.id.rvSavingsRecord);
        tvEmpty = view.findViewById(R.id.tvEmpty);

        rvRecord.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new TransactionAdapter();
        rvRecord.setAdapter(adapter);

        viewModel = new ViewModelProvider(requireActivity()).get(TransactionViewModel.class);
        viewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                List<Transaction> savingsRecord = transactions.stream()
                        .filter(t -> "SAVINGS".equals(t.getType()) || "SPEND_SAVINGS".equals(t.getType()))
                        .collect(Collectors.toList());
                
                adapter.setTransactions(savingsRecord);
                
                if (savingsRecord.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    rvRecord.setVisibility(View.GONE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    rvRecord.setVisibility(View.VISIBLE);
                }
            }
        });

        adapter.setOnTransactionActionListener(new TransactionAdapter.OnTransactionActionListener() {
            @Override
            public void onDelete(Transaction transaction) {
                viewModel.delete(transaction);
                Toast.makeText(getContext(), "Record deleted", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onEdit(Transaction transaction) {
                // Handle edit if needed
            }
        });
    }
}
