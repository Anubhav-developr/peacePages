package com.peacepages.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.peacepages.app.data.local.JournalDao;
import com.peacepages.app.data.local.JournalEntryEntity;
import com.peacepages.app.data.local.PeacePagesDatabase;
import com.peacepages.app.data.model.SampleDataFactory;
import com.peacepages.app.data.remote.FirestorePaths;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JournalRepository {
    private static volatile JournalRepository instance;

    private final JournalDao journalDao;
    private final FirebaseFirestore firestore;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private ListenerRegistration syncRegistration;

    private JournalRepository(Context context) {
        journalDao = PeacePagesDatabase.getInstance(context).journalDao();
        FirebaseFirestore firestoreInstance = null;
        try {
            firestoreInstance = FirebaseFirestore.getInstance();
            FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                    .setPersistenceEnabled(true)
                    .build();
            firestoreInstance.setFirestoreSettings(settings);
        } catch (Exception ignored) {
            firestoreInstance = null;
        }
        firestore = firestoreInstance;
    }

    public static JournalRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (JournalRepository.class) {
                if (instance == null) {
                    instance = new JournalRepository(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    public LiveData<List<JournalEntryEntity>> observeEntries(String userId) {
        startSync(userId);
        return journalDao.observeEntries(userId);
    }

    public LiveData<List<JournalEntryEntity>> observeFavorites(String userId) {
        startSync(userId);
        return journalDao.observeFavorites(userId);
    }

    public LiveData<JournalEntryEntity> observeEntry(String userId, String entryId) {
        startSync(userId);
        return journalDao.observeEntry(userId, entryId);
    }

    public LiveData<List<JournalEntryEntity>> observeEntriesBetween(String userId, long startMillis, long endMillis) {
        startSync(userId);
        return journalDao.observeEntriesBetween(userId, startMillis, endMillis);
    }

    public LiveData<List<JournalEntryEntity>> searchEntries(String userId, String query) {
        startSync(userId);
        return journalDao.searchEntries(userId, query == null ? "" : query);
    }

    public void startSync(String userId) {
        if (userId == null || userId.isEmpty() || firestore == null || syncRegistration != null) {
            return;
        }
        syncRegistration = firestore.collection(FirestorePaths.journalCollection(userId))
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) {
                        return;
                    }
                    List<JournalEntryEntity> remoteEntries = new ArrayList<>();
                    for (QueryDocumentSnapshot snapshot : snapshots) {
                        remoteEntries.add(JournalEntryEntity.fromFirestore(userId, snapshot));
                    }
                    executor.execute(() -> journalDao.upsertAll(remoteEntries));
                });
    }

    public void stopSync() {
        if (syncRegistration != null) {
            syncRegistration.remove();
            syncRegistration = null;
        }
    }

    public void saveEntry(JournalEntryEntity entry, RepositoryCallback<Void> callback) {
        entry.updatedAt = System.currentTimeMillis();
        entry.syncState = JournalEntryEntity.SYNC_PENDING;
        executor.execute(() -> {
            journalDao.upsert(entry);
            if (firestore == null) {
                notifyComplete(callback, null);
                return;
            }
            firestore.document(FirestorePaths.journalDocument(entry.userId, entry.id))
                    .set(entry.toFirestoreMap())
                    .addOnSuccessListener(unused -> executor.execute(() -> {
                        journalDao.updateSyncState(entry.userId, entry.id, JournalEntryEntity.SYNC_SYNCED);
                        notifyComplete(callback, null);
                    }))
                    .addOnFailureListener(throwable -> executor.execute(() -> {
                        journalDao.updateSyncState(entry.userId, entry.id, JournalEntryEntity.SYNC_FAILED);
                        notifyError(callback, throwable);
                    }));
        });
    }

    public void deleteEntry(String userId, String entryId, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            journalDao.deleteById(userId, entryId);
            if (firestore == null) {
                notifyComplete(callback, null);
                return;
            }
            firestore.document(FirestorePaths.journalDocument(userId, entryId))
                    .delete()
                    .addOnSuccessListener(unused -> notifyComplete(callback, null))
                    .addOnFailureListener(throwable -> notifyError(callback, throwable));
        });
    }

    public void toggleFavorite(JournalEntryEntity entry, RepositoryCallback<Void> callback) {
        boolean newFavorite = !entry.favorite;
        long now = System.currentTimeMillis();
        executor.execute(() -> {
            journalDao.updateFavorite(entry.userId, entry.id, newFavorite, now, JournalEntryEntity.SYNC_PENDING);
            entry.favorite = newFavorite;
            entry.updatedAt = now;
            if (firestore == null) {
                notifyComplete(callback, null);
                return;
            }
            firestore.document(FirestorePaths.journalDocument(entry.userId, entry.id))
                    .set(entry.toFirestoreMap())
                    .addOnSuccessListener(unused -> executor.execute(() -> {
                        journalDao.updateSyncState(entry.userId, entry.id, JournalEntryEntity.SYNC_SYNCED);
                        notifyComplete(callback, null);
                    }))
                    .addOnFailureListener(throwable -> executor.execute(() -> {
                        journalDao.updateSyncState(entry.userId, entry.id, JournalEntryEntity.SYNC_FAILED);
                        notifyError(callback, throwable);
                    }));
        });
    }

    public void getEntriesNow(String userId, RepositoryCallback<List<JournalEntryEntity>> callback) {
        executor.execute(() -> {
            try {
                notifyComplete(callback, journalDao.getEntriesNow(userId));
            } catch (Exception exception) {
                notifyError(callback, exception);
            }
        });
    }

    public void seedSampleEntries(String userId) {
        executor.execute(() -> {
            List<JournalEntryEntity> existing = journalDao.getEntriesNow(userId);
            if (existing.isEmpty()) {
                journalDao.upsertAll(SampleDataFactory.createDemoEntries(userId));
            }
        });
    }

    private <T> void notifyComplete(RepositoryCallback<T> callback, T value) {
        if (callback != null) {
            callback.onComplete(value);
        }
    }

    private void notifyError(RepositoryCallback<?> callback, Throwable throwable) {
        if (callback != null) {
            callback.onError(throwable);
        }
    }
}
