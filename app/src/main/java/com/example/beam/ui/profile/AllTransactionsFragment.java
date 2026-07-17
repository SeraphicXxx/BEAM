package com.example.beam.ui.profile;

import android.app.DatePickerDialog;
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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class AllTransactionsFragment extends Fragment {

    private TransactionViewModel viewModel;
    private TransactionAdapter adapter;
    private RecyclerView rvTransactions;
    private TextView tvFilterInfo, tvEmpty;
    private Long filterDate = null;
    private List<Transaction> allTransactionsList = new ArrayList<>();
    private final SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_all_transactions, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvTransactions = view.findViewById(R.id.rvAllTransactions);
        tvFilterInfo = view.findViewById(R.id.tvFilterInfo);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        View btnFilter = view.findViewById(R.id.btnFilterDate);

        rvTransactions.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new TransactionAdapter();
        rvTransactions.setAdapter(adapter);

        viewModel = new ViewModelProvider(requireActivity()).get(TransactionViewModel.class);

        viewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                allTransactionsList = transactions;
                applyFilter();
            }
        });

        btnFilter.setOnClickListener(v -> showDatePicker());

        adapter.setOnTransactionActionListener(new TransactionAdapter.OnTransactionActionListener() {
            @Override
            public void onDelete(Transaction transaction) {
                viewModel.delete(transaction);
                Toast.makeText(getContext(), "Transaction deleted", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onEdit(Transaction transaction) {
                // Handle edit if needed
            }
        });
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        if (filterDate != null) c.setTimeInMillis(filterDate);
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(requireContext(),
                (view, year1, monthOfYear, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year1, monthOfYear, dayOfMonth, 0, 0, 0);
                    selected.set(Calendar.MILLISECOND, 0);
                    filterDate = selected.getTimeInMillis();
                    applyFilter();
                }, year, month, day);

        datePickerDialog.setButton(DatePickerDialog.BUTTON_NEUTRAL, "Clear", (dialog, which) -> {
            filterDate = null;
            applyFilter();
        });

        datePickerDialog.show();
    }

    private void applyFilter() {
        List<Transaction> filtered;
        if (filterDate != null) {
            Calendar filterCal = Calendar.getInstance();
            filterCal.setTimeInMillis(filterDate);
            int year = filterCal.get(Calendar.YEAR);
            int dayOfYear = filterCal.get(Calendar.DAY_OF_YEAR);

            filtered = allTransactionsList.stream().filter(t -> {
                Calendar tCal = Calendar.getInstance();
                tCal.setTimeInMillis(t.getDate());
                return tCal.get(Calendar.YEAR) == year && tCal.get(Calendar.DAY_OF_YEAR) == dayOfYear;
            }).collect(Collectors.toList());

            tvFilterInfo.setText(getString(R.string.all_transactions_filtered, sdf.format(new Date(filterDate))));
        } else {
            filtered = allTransactionsList;
            tvFilterInfo.setText(R.string.all_transactions_showing_all);
        }

        adapter.setTransactions(filtered);
        
        if (filtered.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvTransactions.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvTransactions.setVisibility(View.VISIBLE);
        }
    }
}
