package com.example.beam.ui.profile;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.example.beam.R;
import com.example.beam.data.User;
import com.example.beam.ui.TransactionViewModel;
import com.example.beam.ui.login.UserViewModel;

public class ProfileFragment extends Fragment {

    private UserViewModel userViewModel;
    private TransactionViewModel transactionViewModel;
    private TextView tvName, tvEmail;
    private SharedPreferences prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        transactionViewModel = new ViewModelProvider(requireActivity()).get(TransactionViewModel.class);
        prefs = requireActivity().getSharedPreferences("beam_prefs", Context.MODE_PRIVATE);

        tvName = view.findViewById(R.id.tvUserName);
        tvEmail = view.findViewById(R.id.tvUserEmail);

        userViewModel.getLoggedInUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                tvName.setText(user.getName());
                tvEmail.setText(user.getEmail());
            }
        });

        // Edit Profile
        view.findViewById(R.id.btnEditProfile).setOnClickListener(v -> showEditNameDialog());

        // Dark Mode Switch
        SwitchCompat switchDarkMode = view.findViewById(R.id.switchDarkMode);
        boolean isDarkMode = prefs.getBoolean("dark_mode", false);
        switchDarkMode.setChecked(isDarkMode);
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("dark_mode", isChecked).apply();
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        // Clear All Transactions
        view.findViewById(R.id.itemClearData).setOnClickListener(v -> showClearDataConfirmation());

        // View All Transactions (Filtered by date)
        view.findViewById(R.id.itemTransactions).setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.action_profileFragment_to_allTransactionsFragment));
        
        // View All Savings and Spend History
        view.findViewById(R.id.itemHistory).setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.statsFragment));

        // Logout
        view.findViewById(R.id.btnLogout).setOnClickListener(v -> {
            userViewModel.logout();
            Toast.makeText(getContext(), "Logged out", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(v).navigate(R.id.action_global_loginFragment);
        });
    }

    private void showEditNameDialog() {
        User currentUser = userViewModel.getLoggedInUser().getValue();
        if (currentUser == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(getString(R.string.profile_edit));

        final EditText input = new EditText(requireContext());
        input.setText(currentUser.getName());
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                userViewModel.updateProfile(newName);
                Toast.makeText(getContext(), "Profile updated", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void showClearDataConfirmation() {
        new AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.profile_clear_data))
                .setMessage(getString(R.string.profile_clear_data_confirm))
                .setPositiveButton("Clear All", (dialog, which) -> {
                    transactionViewModel.deleteAll();
                    Toast.makeText(getContext(), getString(R.string.profile_delete_all_success), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
