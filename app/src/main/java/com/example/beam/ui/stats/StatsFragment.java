package com.example.beam.ui.stats;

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
import com.example.beam.data.CategorySpending;
import com.example.beam.data.Transaction;
import com.example.beam.ui.TransactionViewModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class StatsFragment extends Fragment {

    private TransactionViewModel viewModel;
    private TextView tvIncome, tvExpense, tvSavings, tvBalance, tvAnalysis, tvPeriod;
    private RecyclerView rvCategoryStats;
    private CategoryStatsAdapter categoryAdapter;
    private TextView tvEmptyStats;
    private Long filterDate = null;
    private List<Transaction> allTransactions = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stats, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvIncome = view.findViewById(R.id.tvStatsIncome);
        tvExpense = view.findViewById(R.id.tvStatsExpense);
        tvSavings = view.findViewById(R.id.tvStatsSavings);
        tvBalance = view.findViewById(R.id.tvStatsBalance);
        tvAnalysis = view.findViewById(R.id.tvAnalysisText);
        tvPeriod = view.findViewById(R.id.tvPeriod);
        rvCategoryStats = view.findViewById(R.id.rvCategoryStats);
        tvEmptyStats = view.findViewById(R.id.tvEmptyStats);
        View btnFilterDate = view.findViewById(R.id.btnFilterDate);

        rvCategoryStats.setLayoutManager(new LinearLayoutManager(getContext()));
        categoryAdapter = new CategoryStatsAdapter();
        rvCategoryStats.setAdapter(categoryAdapter);

        viewModel = new ViewModelProvider(requireActivity()).get(TransactionViewModel.class);

        viewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                allTransactions = transactions;
                updateStats();
            }
        });

        if (btnFilterDate != null) {
            btnFilterDate.setOnClickListener(v -> showDatePicker());
        }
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
                    updateStats();
                    Toast.makeText(getContext(), "Filtered by date", Toast.LENGTH_SHORT).show();
                }, year, month, day);

        datePickerDialog.setButton(DatePickerDialog.BUTTON_NEUTRAL, "Clear", (dialog, which) -> {
            filterDate = null;
            updateStats();
            Toast.makeText(getContext(), "Date filter cleared", Toast.LENGTH_SHORT).show();
        });

        datePickerDialog.show();
    }

    private void updateStats() {
        List<Transaction> filtered;
        if (filterDate != null) {
            Calendar filterCal = Calendar.getInstance();
            filterCal.setTimeInMillis(filterDate);
            int year = filterCal.get(Calendar.YEAR);
            int dayOfYear = filterCal.get(Calendar.DAY_OF_YEAR);

            filtered = allTransactions.stream().filter(t -> {
                Calendar tCal = Calendar.getInstance();
                tCal.setTimeInMillis(t.getDate());
                return tCal.get(Calendar.YEAR) == year && tCal.get(Calendar.DAY_OF_YEAR) == dayOfYear;
            }).collect(Collectors.toList());
            
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());
            tvPeriod.setText(getString(R.string.stats_history_for, sdf.format(new java.util.Date(filterDate))));
        } else {
            filtered = allTransactions;
            tvPeriod.setText(R.string.stats_subtitle);
        }

        double income = 0, expense = 0, savings = 0, spendSavings = 0;
        Map<String, Double> categoryMap = new HashMap<>();

        for (Transaction t : filtered) {
            switch (t.getType()) {
                case "INCOME":
                    income += t.getAmount();
                    break;
                case "EXPENSE":
                    expense += t.getAmount();
                    if (t.getCategory() != null) {
                        categoryMap.put(t.getCategory(), categoryMap.getOrDefault(t.getCategory(), 0.0) + t.getAmount());
                    }
                    break;
                case "SAVINGS":
                    savings += t.getAmount();
                    break;
                case "SPEND_SAVINGS":
                    spendSavings += t.getAmount();
                    break;
            }
        }

        double netSavings = savings - spendSavings;
        double balance = income - expense - savings;

        tvIncome.setText(String.format(Locale.getDefault(), "₱%.2f", income));
        tvExpense.setText(String.format(Locale.getDefault(), "₱%.2f", expense));
        tvSavings.setText(String.format(Locale.getDefault(), "₱%.2f", netSavings));
        tvBalance.setText(String.format(Locale.getDefault(), "₱%.2f", balance));

        if (balance > 0) {
            tvAnalysis.setText(R.string.stats_positive_balance);
        } else if (balance < 0) {
            tvAnalysis.setText(R.string.stats_negative_balance);
        } else {
            tvAnalysis.setText(R.string.stats_tracking);
        }

        List<CategorySpending> categorySpendings = categoryMap.entrySet().stream()
                .map(e -> new CategorySpending(e.getKey(), e.getValue()))
                .sorted((a, b) -> Double.compare(b.total, a.total))
                .collect(Collectors.toList());

        updateCategoryStats(categorySpendings);
    }

    private void updateCategoryStats(List<CategorySpending> spendings) {
        if (spendings == null || spendings.isEmpty()) {
            rvCategoryStats.setVisibility(View.GONE);
            tvEmptyStats.setVisibility(View.VISIBLE);
        } else {
            rvCategoryStats.setVisibility(View.VISIBLE);
            tvEmptyStats.setVisibility(View.GONE);
            categoryAdapter.setSpendings(spendings);
        }
    }
}
