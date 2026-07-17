package com.example.beam.ui.addtransaction;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.example.beam.R;
import com.example.beam.data.Transaction;
import com.example.beam.ui.TransactionViewModel;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddTransactionFragment extends Fragment {

    private EditText etTitle, etAmount;
    private RadioGroup rgType;
    private Spinner spinnerCategory;
    private TextView tvDate;
    private TransactionViewModel viewModel;
    private Calendar calendar = Calendar.getInstance();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private int editingTransactionId = -1;

    private String[] expenseCategories = {"Food", "Transportation", "Bills", "Shopping", "Entertainment", "Healthcare", "Education", "Others"};
    private String[] incomeCategories = {"Salary", "Allowance", "Freelance", "Business", "Gift", "Others"};
    private String[] savingsCategories = {"Emergency Fund", "Vacation", "Education", "Investment", "Retirement", "General Savings", "Others"};
    private String[] spendSavingsCategories = {"Emergency Use", "Major Purchase", "Bill Payment", "Others"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_transaction, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(TransactionViewModel.class);

        etTitle = view.findViewById(R.id.etTransactionTitle);
        etAmount = view.findViewById(R.id.etAmount);
        rgType = view.findViewById(R.id.rgType);
        spinnerCategory = view.findViewById(R.id.spinnerCategory);
        tvDate = view.findViewById(R.id.tvDate);

        tvDate.setText(dateFormat.format(calendar.getTime()));
        tvDate.setOnClickListener(v -> showDatePicker());

        rgType.setOnCheckedChangeListener((group, checkedId) -> {
            updateCategories(checkedId);
        });

        // Default to Expense if not editing
        updateCategories(R.id.rbExpense);

        view.findViewById(R.id.btnSave).setOnClickListener(v -> saveRecord());

        checkEditMode();
    }

    private void showDatePicker() {
        new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            tvDate.setText(dateFormat.format(calendar.getTime()));
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateCategories(int checkedId) {
        String[] categories;
        if (checkedId == R.id.rbIncome) {
            categories = incomeCategories;
        } else if (checkedId == R.id.rbSavings) {
            categories = savingsCategories;
        } else if (checkedId == R.id.rbSpendSavings) {
            categories = spendSavingsCategories;
        } else {
            categories = expenseCategories;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);
    }

    private void checkEditMode() {
        Bundle args = getArguments();
        if (args != null && args.containsKey("transaction_id")) {
            editingTransactionId = args.getInt("transaction_id");
            etTitle.setText(args.getString("title"));
            etAmount.setText(String.valueOf(args.getDouble("amount")));
            
            String type = args.getString("type");
            if ("INCOME".equals(type)) rgType.check(R.id.rbIncome);
            else if ("SAVINGS".equals(type)) rgType.check(R.id.rbSavings);
            else if ("SPEND_SAVINGS".equals(type)) rgType.check(R.id.rbSpendSavings);
            else rgType.check(R.id.rbExpense);

            updateCategories(rgType.getCheckedRadioButtonId());
            
            String category = args.getString("category");
            ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerCategory.getAdapter();
            if (adapter != null) {
                int pos = adapter.getPosition(category);
                spinnerCategory.setSelection(pos);
            }

            calendar.setTimeInMillis(args.getLong("date"));
            tvDate.setText(dateFormat.format(calendar.getTime()));
            ((TextView)getView().findViewById(R.id.tvAddTitle)).setText("Edit Record");
        }
    }

    private void saveRecord() {
        String title = etTitle.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            Toast.makeText(getContext(), "Description is required", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(amountStr)) {
            Toast.makeText(getContext(), "Amount is required", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        if (amount <= 0) {
            Toast.makeText(getContext(), "Amount must be greater than zero", Toast.LENGTH_SHORT).show();
            return;
        }

        String type;
        int checkedId = rgType.getCheckedRadioButtonId();
        if (checkedId == R.id.rbIncome) type = "INCOME";
        else if (checkedId == R.id.rbSavings) type = "SAVINGS";
        else if (checkedId == R.id.rbSpendSavings) {
            type = "SPEND_SAVINGS";
            Double currentSavings = viewModel.getTotalSavings().getValue();
            if (currentSavings == null || amount > currentSavings) {
                Toast.makeText(getContext(), "Insufficient savings balance", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        else type = "EXPENSE";

        if (spinnerCategory.getSelectedItem() == null) {
            Toast.makeText(getContext(), "Category is required", Toast.LENGTH_SHORT).show();
            return;
        }
        String category = spinnerCategory.getSelectedItem().toString();

        Transaction transaction = new Transaction(title, amount, category, calendar.getTimeInMillis(), type);
        
        if (editingTransactionId != -1) {
            transaction.setId(editingTransactionId);
            viewModel.update(transaction);
            Toast.makeText(getContext(), "Record updated", Toast.LENGTH_SHORT).show();
        } else {
            viewModel.insert(transaction);
            Toast.makeText(getContext(), "Record saved", Toast.LENGTH_SHORT).show();
        }

        Navigation.findNavController(requireView()).navigateUp();
    }
}