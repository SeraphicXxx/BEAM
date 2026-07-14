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
import com.example.beam.R;
import com.example.beam.ui.TransactionViewModel;
import java.util.Locale;

public class WalletFragment extends Fragment {

    private TransactionViewModel transactionViewModel;
    private TextView tvBalance;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_wallet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvBalance = view.findViewById(R.id.tvCardBalance);

        transactionViewModel = new ViewModelProvider(requireActivity()).get(TransactionViewModel.class);

        transactionViewModel.getTotalBalance().observe(getViewLifecycleOwner(), balance -> {
            double value = balance != null ? balance : 0.0;
            tvBalance.setText(String.format(Locale.getDefault(), "$%.2f", value));
        });

        view.findViewById(R.id.btnAddAccount).setOnClickListener(v -> {
            Toast.makeText(getContext(), "Adding multiple accounts coming soon", Toast.LENGTH_SHORT).show();
        });
    }
}