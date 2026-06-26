package com.peacepages.app;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.peacepages.app.data.repository.AuthRepository;
import com.peacepages.app.ui.auth.AuthActivity;
import com.peacepages.app.util.PrivacyLockManager;

public class MainActivity extends AppCompatActivity {
    private boolean unlockedForSession;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (AuthRepository.getInstance().getCurrentUser() == null) {
            startActivity(new Intent(this, AuthActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_main);
        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.navHostFragment);
        if (navHostFragment == null) {
            return;
        }
        NavController navController = navHostFragment.getNavController();
        NavigationUI.setupWithNavController(bottomNavigationView, navController);
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> toolbar.setTitle(destination.getLabel()));
    }

    @Override
    protected void onResume() {
        super.onResume();
        PrivacyLockManager lockManager = new PrivacyLockManager(this);
        if (!unlockedForSession && lockManager.isLockEnabled() && lockManager.canUseBiometrics(this)) {
            lockManager.prompt(this, () -> unlockedForSession = true, this::finish);
        }
    }
}
