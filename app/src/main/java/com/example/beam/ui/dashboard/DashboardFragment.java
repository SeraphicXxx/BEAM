package com.example.beam.ui.dashboard;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.beam.R;
import com.example.beam.data.Transaction;
import com.example.beam.ui.TransactionViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class DashboardFragment extends Fragment implements TransactionAdapter.OnTransactionActionListener {

    private TransactionViewModel viewModel;
    private TransactionAdapter adapter;
    private TextView tvBalance, tvIncome, tvExpense, tvSavings, tvRecentLabel;
    private ChipGroup cgFilters;
    private List<Transaction> allTransactionsList = new ArrayList<>();
    private String currentFilter = "All";
    private Long filterDate = null;

    private final List<String> DEFAULT_CATEGORIES = Arrays.asList(
            "Food", "Food & Drinks", "Transportation", "Transport", "Bills", "Shopping", "Entertainment", "Healthcare", "Health", "Education", "Leisure",
            "Salary", "Allowance", "Freelance", "Business", "Gift",
            "Emergency Fund", "Vacation", "Investment", "Retirement", "General Savings",
            "Emergency Use", "Major Purchase", "Bill Payment"
    );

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
        tvSavings = view.findViewById(R.id.tvSavingsValue);
        tvRecentLabel = view.findViewById(R.id.tvRecentLabel);
        TextView tvWelcome = view.findViewById(R.id.tvWelcome);
        CardView cardBalance = view.findViewById(R.id.cardBalance);
        RecyclerView recyclerView = view.findViewById(R.id.rvTransactions);
        cgFilters = view.findViewById(R.id.cgFilters);
        View btnFilterDate = view.findViewById(R.id.btnFilterDate);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new TransactionAdapter();
        adapter.setOnTransactionActionListener(this);
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(requireActivity()).get(TransactionViewModel.class);

        viewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                allTransactionsList = transactions;
                updateFilterChips(transactions);
                applyFilter();
            }
        });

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
        });

        if (btnFilterDate != null) {
            btnFilterDate.setOnClickListener(v -> showDatePicker());
        }

        // Load and apply animations
        Animation fadeInSlideUp = AnimationUtils.loadAnimation(requireContext(), R.anim.fade_in_slide_up);
        
        tvWelcome.startAnimation(fadeInSlideUp);
        cardBalance.startAnimation(fadeInSlideUp);
        tvRecentLabel.startAnimation(fadeInSlideUp);
        recyclerView.startAnimation(fadeInSlideUp);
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
                    Toast.makeText(getContext(), "Filtered by date", Toast.LENGTH_SHORT).show();
                }, year, month, day);
        
        datePickerDialog.setButton(DatePickerDialog.BUTTON_NEUTRAL, "Clear", (dialog, which) -> {
            filterDate = null;
            applyFilter();
            Toast.makeText(getContext(), "Date filter cleared", Toast.LENGTH_SHORT).show();
        });
        
        datePickerDialog.show();
    }

    private void updateFilterChips(List<Transaction> transactions) {
        List<String> filterOptions = new ArrayList<>();
        filterOptions.add("All");
        filterOptions.add("Income");
        filterOptions.add("Expenses");
        filterOptions.add("Savings");
        filterOptions.add("Spend Savings");

        Set<String> allCategories = new HashSet<>(DEFAULT_CATEGORIES);
        
        for (Transaction t : transactions) {
            String cat = t.getCategory();
            if (cat != null && !cat.isEmpty() && !"Others".equals(cat)) {
                allCategories.add(cat);
            }
        }

        List<String> sortedCategories = allCategories.stream().sorted().collect(Collectors.toList());
        for (String category : sortedCategories) {
            if (!filterOptions.contains(category)) {
                filterOptions.add(category);
            }
        }
        filterOptions.add("Others");

        cgFilters.removeAllViews();
        
        for (String category : filterOptions) {
            Chip chip = new Chip(requireContext());
            chip.setText(category);
            chip.setCheckable(true);
            chip.setClickable(true);
            
            if (category.equals(currentFilter)) {
                chip.setChecked(true);
            }
            
            chip.setOnClickListener(v -> {
                currentFilter = category;
                applyFilter();
            });
            
            cgFilters.addView(chip);
        }
    }

    private void applyFilter() {
        List<Transaction> filtered = new ArrayList<>(allTransactionsList);

        // Filter by date first if selected
        if (filterDate != null) {
            Calendar filterCal = Calendar.getInstance();
            filterCal.setTimeInMillis(filterDate);
            int year = filterCal.get(Calendar.YEAR);
            int dayOfYear = filterCal.get(Calendar.DAY_OF_YEAR);

            filtered = filtered.stream().filter(t -> {
                Calendar tCal = Calendar.getInstance();
                tCal.setTimeInMillis(t.getDate());
                return tCal.get(Calendar.YEAR) == year && tCal.get(Calendar.DAY_OF_YEAR) == dayOfYear;
            }).collect(Collectors.toList());

            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            tvRecentLabel.setText(getString(R.string.dashboard_transactions_for, sdf.format(new Date(filterDate))));
        } else {
            tvRecentLabel.setText(R.string.dashboard_recent_transactions);
        }

        // Then filter by type/category
        switch (currentFilter) {
            case "All":
                break;
            case "Income":
                filtered = filtered.stream()
                        .filter(t -> "INCOME".equals(t.getType()))
                        .collect(Collectors.toList());
                break;
            case "Expenses":
                filtered = filtered.stream()
                        .filter(t -> "EXPENSE".equals(t.getType()))
                        .collect(Collectors.toList());
                break;
            case "Savings":
                filtered = filtered.stream()
                        .filter(t -> "SAVINGS".equals(t.getType()))
                        .collect(Collectors.toList());
                break;
            case "Spend Savings":
                filtered = filtered.stream()
                        .filter(t -> "SPEND_SAVINGS".equals(t.getType()))
                        .collect(Collectors.toList());
                break;
            default:
                filtered = filtered.stream()
                        .filter(t -> t.getCategory() != null && t.getCategory().equals(currentFilter))
                        .collect(Collectors.toList());
                break;
        }
        adapter.setTransactions(filtered);
    }

    @Override
    public void onDelete(Transaction transaction) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Transaction")
                .setMessage("Are you sure you want to delete this transaction?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    viewModel.delete(transaction);
                    Toast.makeText(getContext(), "Transaction deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onEdit(Transaction transaction) {
        Bundle bundle = new Bundle();
        bundle.putInt("transaction_id", transaction.getId());
        bundle.putString("title", transaction.getTitle());
        bundle.putDouble("amount", transaction.getAmount());
        bundle.putString("type", transaction.getType());
        bundle.putString("category", transaction.getCategory());
        bundle.putLong("date", transaction.getDate());
        Navigation.findNavController(requireView()).navigate(R.id.addTransactionFragment, bundle);
    }
}
