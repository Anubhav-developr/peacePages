package com.peacepages.app.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;
import com.peacepages.app.data.model.UserProfile;
import com.peacepages.app.data.remote.FirestorePaths;
import com.peacepages.app.util.Result;

public class AuthRepository {
    private static volatile AuthRepository instance;

    private final FirebaseAuth auth;
    private final FirebaseFirestore firestore;
    private final MutableLiveData<FirebaseUser> currentUser = new MutableLiveData<>();
    private final Exception firebaseInitError;

    private AuthRepository() {
        FirebaseAuth authInstance = null;
        FirebaseFirestore firestoreInstance = null;
        Exception initError = null;
        try {
            authInstance = FirebaseAuth.getInstance();
            firestoreInstance = FirebaseFirestore.getInstance();
            authInstance.addAuthStateListener(firebaseAuth -> currentUser.postValue(firebaseAuth.getCurrentUser()));
            currentUser.postValue(authInstance.getCurrentUser());
        } catch (Exception exception) {
            initError = exception;
            currentUser.postValue(null);
        }
        auth = authInstance;
        firestore = firestoreInstance;
        firebaseInitError = initError;
    }

    public static AuthRepository getInstance() {
        if (instance == null) {
            synchronized (AuthRepository.class) {
                if (instance == null) {
                    instance = new AuthRepository();
                }
            }
        }
        return instance;
    }

    public LiveData<FirebaseUser> observeCurrentUser() {
        return currentUser;
    }

    public FirebaseUser getCurrentUser() {
        return auth == null ? null : auth.getCurrentUser();
    }

    public void signInWithEmail(String email, String password, MutableLiveData<Result<FirebaseUser>> result) {
        if (!isFirebaseReady(result)) {
            return;
        }
        result.setValue(Result.loading());
        try {
            auth.signInWithEmailAndPassword(email.trim(), password)
                    .addOnCompleteListener(task -> handleAuthTask(task, result));
        } catch (Exception exception) {
            result.setValue(Result.error(exception));
        }
    }

    public void createAccount(String email, String password, MutableLiveData<Result<FirebaseUser>> result) {
        createAccount(email, password, "", result);
    }

    public void createAccount(String email, String password, String displayName, MutableLiveData<Result<FirebaseUser>> result) {
        if (!isFirebaseReady(result)) {
            return;
        }
        result.setValue(Result.loading());
        try {
            auth.createUserWithEmailAndPassword(email.trim(), password)
                    .addOnCompleteListener(task -> {
                        if (!task.isSuccessful() || task.getResult() == null) {
                            result.setValue(Result.error(task.getException()));
                            return;
                        }
                        FirebaseUser user = task.getResult().getUser();
                        String safeDisplayName = displayName == null ? "" : displayName.trim();
                        if (user == null || safeDisplayName.isEmpty()) {
                            ensureUserProfile(user, safeDisplayName);
                            result.setValue(Result.success(user));
                            return;
                        }
                        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                .setDisplayName(safeDisplayName)
                                .build();
                        user.updateProfile(profileUpdates)
                                .addOnCompleteListener(profileTask -> {
                                    ensureUserProfile(user, safeDisplayName);
                                    if (profileTask.isSuccessful()) {
                                        result.setValue(Result.success(user));
                                    } else {
                                        result.setValue(Result.error(profileTask.getException()));
                                    }
                                });
                    });
        } catch (Exception exception) {
            result.setValue(Result.error(exception));
        }
    }

    public void signInWithGoogleIdToken(String idToken, MutableLiveData<Result<FirebaseUser>> result) {
        if (!isFirebaseReady(result)) {
            return;
        }
        result.setValue(Result.loading());
        try {
            AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
            auth.signInWithCredential(credential)
                    .addOnCompleteListener(task -> {
                        handleAuthTask(task, result);
                        if (task.isSuccessful() && task.getResult() != null) {
                            ensureUserProfile(task.getResult().getUser());
                        }
                    });
        } catch (Exception exception) {
            result.setValue(Result.error(exception));
        }
    }

    public void signOut() {
        if (auth != null) {
            auth.signOut();
        }
    }

    private boolean isFirebaseReady(MutableLiveData<Result<FirebaseUser>> result) {
        if (auth == null) {
            result.setValue(Result.error(firebaseInitError == null
                    ? new IllegalStateException("Firebase is not configured.")
                    : firebaseInitError));
            return false;
        }
        return true;
    }

    private void handleAuthTask(Task<?> task, MutableLiveData<Result<FirebaseUser>> result) {
        if (task.isSuccessful()) {
            result.setValue(Result.success(auth.getCurrentUser()));
        } else {
            result.setValue(Result.error(task.getException()));
        }
    }

    private void ensureUserProfile(FirebaseUser user) {
        ensureUserProfile(user, "");
    }

    private void ensureUserProfile(FirebaseUser user, String displayNameOverride) {
        if (user == null || firestore == null) {
            return;
        }
        String displayName = displayNameOverride == null || displayNameOverride.trim().isEmpty()
                ? (user.getDisplayName() == null ? "" : user.getDisplayName())
                : displayNameOverride.trim();
        UserProfile profile = new UserProfile(user.getUid(), displayName, user.getEmail());
        firestore.document(FirestorePaths.userDocument(user.getUid())).set(profile);
    }
}
