package com.example.beam;

import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import com.google.android.material.bottomappbar.BottomAppBar;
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
        BottomAppBar bottomAppBar = findViewById(R.id.bottomAppBar);
        FloatingActionButton fab = findViewById(R.id.fabAddTransaction);

        // Handle placeholder item selection
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.placeholder) {
                return false;
            }
            return NavigationUI.onNavDestinationSelected(item, navController);
        });

        // Sync menu state and handle visibility
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            int id = destination.getId();
            
            if (bottomNav.getMenu().findItem(id) != null) {
                bottomNav.getMenu().findItem(id).setChecked(true);
            }

            // Professional visibility transitions
            if (id == R.id.loginFragment || id == R.id.signupFragment || id == R.id.addTransactionFragment) {
                fab.hide();
                if (id == R.id.loginFragment || id == R.id.signupFragment) {
                    bottomAppBar.setVisibility(View.GONE);
                } else {
                    bottomAppBar.setVisibility(View.VISIBLE);
                }
            } else {
                bottomAppBar.setVisibility(View.VISIBLE);
                fab.show();
            }
        });

        fab.setOnClickListener(view -> navController.navigate(R.id.addTransactionFragment));
    }
}