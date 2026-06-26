package com.peacepages.app.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;
import com.peacepages.app.data.repository.AuthRepository;
import com.peacepages.app.util.Result;

public class AuthViewModel extends ViewModel {
    private final AuthRepository authRepository = AuthRepository.getInstance();
    private final MutableLiveData<Result<FirebaseUser>> authResult = new MutableLiveData<>();

    public LiveData<FirebaseUser> currentUser() {
        return authRepository.observeCurrentUser();
    }

    public LiveData<Result<FirebaseUser>> authResult() {
        return authResult;
    }

    public void signInWithEmail(String email, String password) {
        authRepository.signInWithEmail(email, password, authResult);
    }

    public void createAccount(String email, String password) {
        authRepository.createAccount(email, password, authResult);
    }

    public void createAccount(String email, String password, String displayName) {
        authRepository.createAccount(email, password, displayName, authResult);
    }

    public void signInWithGoogleToken(String idToken) {
        authRepository.signInWithGoogleIdToken(idToken, authResult);
    }
}
