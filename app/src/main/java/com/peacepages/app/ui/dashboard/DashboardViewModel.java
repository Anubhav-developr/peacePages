package com.peacepages.app.ui.dashboard;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseUser;
import com.peacepages.app.data.local.JournalEntryEntity;
import com.peacepages.app.data.repository.AuthRepository;
import com.peacepages.app.data.repository.JournalRepository;

import java.util.ArrayList;
import java.util.List;

public class DashboardViewModel extends AndroidViewModel {
    private final AuthRepository authRepository = AuthRepository.getInstance();
    private final JournalRepository journalRepository;
    private LiveData<List<JournalEntryEntity>> entries;

    public DashboardViewModel(@NonNull Application application) {
        super(application);
        journalRepository = JournalRepository.getInstance(application);
    }

    public LiveData<List<JournalEntryEntity>> entries() {
        FirebaseUser user = authRepository.getCurrentUser();
        if (user == null) {
            MutableLiveData<List<JournalEntryEntity>> empty = new MutableLiveData<>();
            empty.setValue(new ArrayList<>());
            return empty;
        }
        if (entries == null) {
            entries = journalRepository.observeEntries(user.getUid());
        }
        return entries;
    }
}
