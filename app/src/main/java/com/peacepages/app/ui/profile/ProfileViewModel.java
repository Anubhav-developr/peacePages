package com.peacepages.app.ui.profile;

import android.app.Application;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseUser;
import com.peacepages.app.R;
import com.peacepages.app.data.local.JournalEntryEntity;
import com.peacepages.app.data.repository.AuthRepository;
import com.peacepages.app.data.repository.JournalRepository;
import com.peacepages.app.data.repository.RepositoryCallback;
import com.peacepages.app.util.PdfExporter;
import com.peacepages.app.util.Result;

import java.io.File;
import java.util.List;

public class ProfileViewModel extends AndroidViewModel {
    private final AuthRepository authRepository = AuthRepository.getInstance();
    private final JournalRepository journalRepository;
    private final MutableLiveData<Result<File>> exportResult = new MutableLiveData<>();

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        journalRepository = JournalRepository.getInstance(application);
    }

    public FirebaseUser currentUser() {
        return authRepository.getCurrentUser();
    }

    public LiveData<Result<File>> exportResult() {
        return exportResult;
    }

    public void exportEntries() {
        FirebaseUser user = currentUser();
        if (user == null) {
            exportResult.setValue(Result.error(new IllegalStateException(getApplication().getString(R.string.sign_in_before_exporting))));
            return;
        }
        exportResult.setValue(Result.loading());
        journalRepository.getEntriesNow(user.getUid(), new RepositoryCallback<List<JournalEntryEntity>>() {
            @Override
            public void onComplete(List<JournalEntryEntity> entries) {
                try {
                    File file = new PdfExporter().export(getApplication(), entries);
                    exportResult.postValue(Result.success(file));
                } catch (Exception exception) {
                    exportResult.postValue(Result.error(exception));
                }
            }

            @Override
            public void onError(Throwable throwable) {
                exportResult.postValue(Result.error(throwable));
            }
        });
    }

    public void signOut() {
        journalRepository.stopSync();
        authRepository.signOut();
    }
}
