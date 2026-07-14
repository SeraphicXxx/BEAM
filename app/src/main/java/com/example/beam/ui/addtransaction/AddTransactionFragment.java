package com.example.beam.ui.addtransaction;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.example.beam.R;
import com.example.beam.data.Transaction;
import com.example.beam.ui.TransactionViewModel;

public class AddTransactionFragment extends Fragment {

    private EditText etTitle, etAmount;
    private RadioGroup rgType;
    private Spinner spinnerCategory;
    private TransactionViewModel viewModel;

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
        View btnSave = view.findViewById(R.id.btnSave);

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();

            if (title.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double amount = Double.parseDouble(amountStr);
                String type = rgType.getCheckedRadioButtonId() == R.id.rbIncome ? "INCOME" : "EXPENSE";
                String category = spinnerCategory.getSelectedItem().toString();
                
                Transaction transaction = new Transaction(title, amount, category, System.currentTimeMillis(), type);
                viewModel.insert(transaction);

                Toast.makeText(getContext(), "Transaction saved", Toast.LENGTH_SHORT).show();
                Navigation.findNavController(v).navigateUp();
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
            }
        });
    }
}