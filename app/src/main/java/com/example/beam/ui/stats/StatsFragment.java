package com.example.beam.ui.stats;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.beam.R;
import com.example.beam.data.CategorySpending;
import com.example.beam.ui.TransactionViewModel;
import java.util.List;
import java.util.Locale;

public class StatsFragment extends Fragment {

    private TransactionViewModel viewModel;
    private TextView tvIncome, tvExpense, tvSavings, tvBalance, tvAnalysis;
    private ProgressBar pbCat1, pbCat2;
    private TextView tvCat1Name, tvCat1Amount, tvCat2Name, tvCat2Amount;
    private View rlCat1, rlCat2;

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

        tvCat1Name = view.findViewById(R.id.tvCat1Name);
        tvCat1Amount = view.findViewById(R.id.tvCat1Amount);
        pbCat1 = view.findViewById(R.id.pbCat1);
        rlCat1 = view.findViewById(R.id.rlCat1);

        tvCat2Name = view.findViewById(R.id.tvCat2Name);
        tvCat2Amount = view.findViewById(R.id.tvCat2Amount);
        pbCat2 = view.findViewById(R.id.pbCat2);
        rlCat2 = view.findViewById(R.id.rlCat2);

        viewModel = new ViewModelProvider(requireActivity()).get(TransactionViewModel.class);

        viewModel.getTotalIncome().observe(getViewLifecycleOwner(), income -> {
            double value = income != null ? income : 0.0;
            tvIncome.setText(String.format(Locale.getDefault(), "₱%.2f", value));
        });

        viewModel.getTotalExpense().observe(getViewLifecycleOwner(), expense -> {
            double value = expense != null ? expense : 0.0;
            tvExpense.setText(String.format(Locale.getDefault(), "₱%.2f", value));
        });

        viewModel.getTotalSavings().observe(getViewLifecycleOwner(), savings -> {
            double value = savings != null ? savings : 0.0;
            tvSavings.setText(String.format(Locale.getDefault(), "₱%.2f", value));
        });

        viewModel.getTotalBalance().observe(getViewLifecycleOwner(), balance -> {
            double value = balance != null ? balance : 0.0;
            tvBalance.setText(String.format(Locale.getDefault(), "₱%.2f", value));
            
            if (value > 0) {
                tvAnalysis.setText("Great job! You have a positive balance.");
            } else if (value < 0) {
                tvAnalysis.setText("Budget alert: Your spending exceeds your income.");
            } else {
                tvAnalysis.setText("Tracking your spending trends...");
            }
        });

        viewModel.getExpenseByCategory().observe(getViewLifecycleOwner(), this::updateCategoryStats);
    }

    private void updateCategoryStats(List<CategorySpending> spendings) {
        if (spendings == null || spendings.isEmpty()) {
            rlCat1.setVisibility(View.GONE);
            rlCat2.setVisibility(View.GONE);
            return;
        }

        double totalExpense = 0;
        for (CategorySpending s : spendings) totalExpense += s.total;

        if (totalExpense == 0) return;

        // Top Category 1
        rlCat1.setVisibility(View.VISIBLE);
        CategorySpending s1 = spendings.get(0);
        tvCat1Name.setText(s1.category);
        tvCat1Amount.setText(String.format(Locale.getDefault(), "₱%.2f", s1.total));
        pbCat1.setProgress((int) ((s1.total / totalExpense) * 100));

        // Top Category 2
        if (spendings.size() > 1) {
            rlCat2.setVisibility(View.VISIBLE);
            CategorySpending s2 = spendings.get(1);
            tvCat2Name.setText(s2.category);
            tvCat2Amount.setText(String.format(Locale.getDefault(), "₱%.2f", s2.total));
            pbCat2.setProgress((int) ((s2.total / totalExpense) * 100));
        } else {
            rlCat2.setVisibility(View.GONE);
        }
    }
}