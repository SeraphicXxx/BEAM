package com.example.beam.ui.wallet;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.example.beam.R;
import com.example.beam.ui.TransactionViewModel;
import java.util.Locale;

public class WalletFragment extends Fragment {

    private TransactionViewModel viewModel;
    private TextView tvSavings;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_wallet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvSavings = view.findViewById(R.id.tvSavingsValue);
        View btnViewRecord = view.findViewById(R.id.btnViewRecord);

        viewModel = new ViewModelProvider(requireActivity()).get(TransactionViewModel.class);
        viewModel.getTotalSavings().observe(getViewLifecycleOwner(), savings -> {
            double value = savings != null ? savings : 0.0;
            tvSavings.setText(String.format(Locale.getDefault(), "₱%.2f", value));
        });

        if (btnViewRecord != null) {
            btnViewRecord.setOnClickListener(v -> {
                Navigation.findNavController(v).navigate(R.id.action_walletFragment_to_savingsRecordFragment);
            });
        }
    }
}
