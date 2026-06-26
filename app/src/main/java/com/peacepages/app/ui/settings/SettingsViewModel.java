package com.peacepages.app.ui.settings;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.peacepages.app.data.repository.SettingsRepository;
import com.peacepages.app.util.PrivacyLockManager;
import com.peacepages.app.worker.ReminderScheduler;

public class SettingsViewModel extends AndroidViewModel {
    private final SettingsRepository settingsRepository;
    private final PrivacyLockManager privacyLockManager;

    public SettingsViewModel(@NonNull Application application) {
        super(application);
        settingsRepository = new SettingsRepository(application);
        privacyLockManager = new PrivacyLockManager(application);
    }

    public boolean isDarkMode() {
        return settingsRepository.isDarkMode();
    }

    public void setDarkMode(boolean enabled) {
        settingsRepository.setDarkMode(enabled);
    }

    public boolean isDailyReminderEnabled() {
        return settingsRepository.isDailyReminderEnabled();
    }

    public void setDailyReminderEnabled(boolean enabled) {
        settingsRepository.setDailyReminderEnabled(enabled);
        if (enabled) {
            ReminderScheduler.scheduleDaily(getApplication());
        } else {
            ReminderScheduler.cancel(getApplication());
        }
    }

    public boolean isPrivacyLockEnabled() {
        return privacyLockManager.isLockEnabled();
    }

    public void setPrivacyLockEnabled(boolean enabled) {
        privacyLockManager.setLockEnabled(enabled);
    }

    public String language() {
        return settingsRepository.getLanguage();
    }

    public void setLanguage(String language) {
        settingsRepository.setLanguage(language);
    }
}
