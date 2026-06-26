package com.peacepages.app.ui.settings;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.peacepages.app.R;
import com.peacepages.app.util.PrivacyLockManager;

public class SettingsFragment extends Fragment {
    private static final int NOTIFICATION_PERMISSION_REQUEST = 44;
    private SettingsViewModel viewModel;
    private SwitchMaterial reminderSwitch;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(SettingsViewModel.class);
        SwitchMaterial darkModeSwitch = view.findViewById(R.id.darkModeSwitch);
        reminderSwitch = view.findViewById(R.id.reminderSwitch);
        SwitchMaterial privacyLockSwitch = view.findViewById(R.id.privacyLockSwitch);
        RadioGroup languageGroup = view.findViewById(R.id.languageGroup);
        RadioButton englishRadio = view.findViewById(R.id.englishRadio);
        RadioButton hindiRadio = view.findViewById(R.id.hindiRadio);

        darkModeSwitch.setChecked(viewModel.isDarkMode());
        reminderSwitch.setChecked(viewModel.isDailyReminderEnabled());
        privacyLockSwitch.setChecked(viewModel.isPrivacyLockEnabled());
        if ("hi".equals(viewModel.language())) {
            hindiRadio.setChecked(true);
        } else {
            englishRadio.setChecked(true);
        }

        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> viewModel.setDarkMode(isChecked));
        reminderSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked && !hasNotificationPermission()) {
                reminderSwitch.setChecked(false);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_REQUEST);
                }
                return;
            }
            viewModel.setDailyReminderEnabled(isChecked);
        });
        privacyLockSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            PrivacyLockManager lockManager = new PrivacyLockManager(requireContext());
            if (isChecked && !lockManager.canUseBiometrics(requireContext())) {
                privacyLockSwitch.setChecked(false);
                Snackbar.make(requireView(), R.string.set_device_lock_first, Snackbar.LENGTH_LONG).show();
                return;
            }
            viewModel.setPrivacyLockEnabled(isChecked);
        });
        languageGroup.setOnCheckedChangeListener((group, checkedId) -> {
            String language = checkedId == R.id.hindiRadio ? "hi" : "en";
            if (!language.equals(viewModel.language())) {
                viewModel.setLanguage(language);
                requireActivity().recreate();
            }
        });
    }

    private boolean hasNotificationPermission() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == NOTIFICATION_PERMISSION_REQUEST
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            reminderSwitch.setChecked(true);
        }
    }
}
