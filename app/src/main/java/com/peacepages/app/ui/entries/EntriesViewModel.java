package com.peacepages.app.ui.entries;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseUser;
import com.peacepages.app.data.local.JournalEntryEntity;
import com.peacepages.app.data.repository.AuthRepository;
import com.peacepages.app.data.repository.JournalRepository;
import com.peacepages.app.data.repository.RepositoryCallback;
import com.peacepages.app.util.Result;

import java.util.ArrayList;
import java.util.List;

public class EntriesViewModel extends AndroidViewModel {
    private final AuthRepository authRepository = AuthRepository.getInstance();
    private final JournalRepository journalRepository;
    private final MutableLiveData<Result<Void>> actionResult = new MutableLiveData<>();
    private LiveData<List<JournalEntryEntity>> entries;

    public EntriesViewModel(@NonNull Application application) {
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

    public LiveData<Result<Void>> actionResult() {
        return actionResult;
    }

    public void toggleFavorite(JournalEntryEntity entry) {
        journalRepository.toggleFavorite(entry, new RepositoryCallback<Void>() {
            @Override
            public void onComplete(Void value) {
                actionResult.postValue(Result.success(null));
            }

            @Override
            public void onError(Throwable throwable) {
                actionResult.postValue(Result.error(throwable));
            }
        });
    }
}
