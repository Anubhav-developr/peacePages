package com.peacepages.app.ui.editor;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseUser;
import com.peacepages.app.R;
import com.peacepages.app.data.local.JournalEntryEntity;
import com.peacepages.app.data.model.Mood;
import com.peacepages.app.data.repository.AuthRepository;
import com.peacepages.app.data.repository.JournalRepository;
import com.peacepages.app.data.repository.RepositoryCallback;
import com.peacepages.app.util.Result;

public class JournalEditorViewModel extends AndroidViewModel {
    private final AuthRepository authRepository = AuthRepository.getInstance();
    private final JournalRepository journalRepository;
    private final MutableLiveData<Result<Void>> saveResult = new MutableLiveData<>();

    public JournalEditorViewModel(@NonNull Application application) {
        super(application);
        journalRepository = JournalRepository.getInstance(application);
    }

    public LiveData<Result<Void>> saveResult() {
        return saveResult;
    }

    public void saveEntry(
            String title,
            String richTextHtml,
            String plainText,
            Mood mood,
            String gratitudePrompt,
            String gratitudeResponse,
            String reflectionQuestion,
            String reflectionAnswer,
            boolean favorite
    ) {
        FirebaseUser user = authRepository.getCurrentUser();
        if (user == null) {
            saveResult.setValue(Result.error(new IllegalStateException(getApplication().getString(R.string.sign_in_before_saving))));
            return;
        }
        JournalEntryEntity entry = new JournalEntryEntity();
        entry.userId = user.getUid();
        entry.title = title == null || title.trim().isEmpty() ? getApplication().getString(R.string.untitled_reflection) : title.trim();
        entry.richTextHtml = richTextHtml == null ? "" : richTextHtml;
        entry.plainText = plainText == null ? "" : plainText.trim();
        entry.mood = mood.name();
        entry.gratitudePrompt = gratitudePrompt == null ? "" : gratitudePrompt;
        entry.gratitudeResponse = gratitudeResponse == null ? "" : gratitudeResponse.trim();
        entry.reflectionQuestion = reflectionQuestion == null ? "" : reflectionQuestion.trim();
        entry.reflectionAnswer = reflectionAnswer == null ? "" : reflectionAnswer.trim();
        entry.favorite = favorite;
        entry.createdAt = System.currentTimeMillis();
        entry.updatedAt = entry.createdAt;

        saveResult.setValue(Result.loading());
        journalRepository.saveEntry(entry, new RepositoryCallback<Void>() {
            @Override
            public void onComplete(Void value) {
                saveResult.postValue(Result.success(null));
            }

            @Override
            public void onError(Throwable throwable) {
                saveResult.postValue(Result.error(throwable));
            }
        });
    }
}
