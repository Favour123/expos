package com.finance.mobile.ui.main;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.finance.mobile.R;
import com.finance.mobile.data.repo.AuthRepository;
import com.finance.mobile.ui.auth.AuthActivity;
import com.finance.mobile.ui.main.fragments.AddTransactionFragment;
import com.finance.mobile.ui.main.fragments.DashboardFragment;
import com.finance.mobile.ui.main.fragments.HistoryFragment;
import com.finance.mobile.ui.main.fragments.ScanQrFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity implements DashboardFragment.DashboardActions {
    private String userId;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userId = getIntent().getStringExtra("user_id");
        userName = getIntent().getStringExtra("user_name");
        if (userId == null) {
            goToAuth();
            return;
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_dashboard) {
                showFragment(DashboardFragment.newInstance(userId, userName));
                return true;
            }
            if (item.getItemId() == R.id.nav_add) {
                showFragment(AddTransactionFragment.newInstance(userId));
                return true;
            }
            if (item.getItemId() == R.id.nav_history) {
                showFragment(HistoryFragment.newInstance(userId));
                return true;
            }
            if (item.getItemId() == R.id.nav_scan) {
                showFragment(ScanQrFragment.newInstance());
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_dashboard);
        }
    }

    private void showFragment(@NonNull Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    @Override
    public void onLogout() {
        new AuthRepository(this).logout();
        goToAuth();
    }

    private void goToAuth() {
        startActivity(new Intent(this, AuthActivity.class));
        finish();
    }
}
