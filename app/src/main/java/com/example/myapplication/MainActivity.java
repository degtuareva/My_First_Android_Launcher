package com.example.myapplication;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.myapplication.ui.fragment.CalculatorFragment;
import com.example.myapplication.ui.fragment.ComparisonFragment;
import com.example.myapplication.ui.fragment.EarlyRepaymentFragment;
import com.example.myapplication.ui.fragment.HistoryFragment;
import com.example.myapplication.ui.fragment.ReminderFragment;
import com.example.myapplication.ui.fragment.WelcomeFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import dagger.hilt.android.AndroidEntryPoint;


@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        // По умолчанию открываем заставку(только при первом запуске)
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new WelcomeFragment())
                    .commit();
        }

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment fragment = null;

            if (id == R.id.nav_calculator) {
                fragment = new CalculatorFragment();
            } else if (id == R.id.nav_history) {
                fragment = new HistoryFragment();
            } else if (id == R.id.nav_compare) {
                fragment = new ComparisonFragment();
            } else if (id == R.id.nav_reminders) {
                fragment = new ReminderFragment();
            } else if (id == R.id.nav_early) {
                fragment = new EarlyRepaymentFragment();
            }

            if (fragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, fragment)
                        .commit();
                return true;
            }
            return false;
        });
    }
}