package com.example.beam;

import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NavHostFragment navHostFragment = (NavHostFragment)
                getSupportFragmentManager().findFragmentById(R.id.navHostFragment);
        NavController navController = navHostFragment.getNavController();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        FloatingActionButton fab = findViewById(R.id.fabAddTransaction);

        NavigationUI.setupWithNavController(bottomNav, navController);

        // Hide bottom nav and FAB on the login and signup screens
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            int id = destination.getId();
            if (id == R.id.loginFragment || id == R.id.signupFragment) {
                bottomNav.setVisibility(View.GONE);
                fab.setVisibility(View.GONE);
            } else {
                bottomNav.setVisibility(View.VISIBLE);
                fab.setVisibility(View.VISIBLE);
            }
        });

        fab.setOnClickListener(view -> navController.navigate(R.id.addTransactionFragment));
    }
}